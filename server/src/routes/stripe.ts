import { Router, Request, Response } from 'express';
import Stripe from 'stripe';
import { PrismaClient } from '@prisma/client';
import { authenticateToken } from './auth';

const router = Router();
const prisma = new PrismaClient();
const stripeKey = process.env.STRIPE_SECRET_KEY || '';
const stripe = new Stripe(stripeKey, { apiVersion: '2023-10-16' as any });

// Create Stripe Checkout Session
router.post('/checkout', authenticateToken, async (req: any, res: Response): Promise<any> => {
  const { tier } = req.body; // 'creator_pro' or 'studio_max'
  const userId = req.userId;

  if (!stripeKey) {
    console.warn('STRIPE_SECRET_KEY is not configured. Simulating secure checkout flow.');
    return res.json({
      sessionId: 'sess_mock_stripe_checkout',
      url: `${req.headers.origin || 'http://localhost:5173'}/dashboard?payment_success=true&tier=${tier}`
    });
  }

  const priceId = tier === 'creator_pro' ? process.env.STRIPE_PRO_PRICE_ID : process.env.STRIPE_MAX_PRICE_ID;

  try {
    const user = await prisma.user.findUnique({ where: { id: userId } });
    if (!user) return res.status(404).json({ error: 'User not found' });

    const session = await stripe.checkout.sessions.create({
      payment_method_types: ['card'],
      line_items: [{ price: priceId, quantity: 1 }],
      mode: 'subscription',
      success_url: `${req.headers.origin}/dashboard?payment_success=true&tier=${tier}`,
      cancel_url: `${req.headers.origin}/pricing`,
      client_reference_id: userId,
      customer_email: user.email
    });

    res.json({ sessionId: session.id, url: session.url });
  } catch (error) {
    console.error('Stripe session creation failed:', error);
    res.status(500).json({ error: 'Stripe transaction initialization failed' });
  }
});

// Stripe Webhook handler to sync subscriptions
router.post('/webhook', async (req: Request, res: Response): Promise<any> => {
  const sig = req.headers['stripe-signature'] as string;
  const endpointSecret = process.env.STRIPE_WEBHOOK_SECRET || '';

  let event: Stripe.Event;

  try {
    event = stripe.webhooks.constructEvent(req.body, sig, endpointSecret);
  } catch (err: any) {
    return res.status(400).send(`Webhook Error: ${err.message}`);
  }

  // Handle subscription success events
  if (event.type === 'checkout.session.completed') {
    const session = event.data.object as Stripe.Checkout.Session;
    const userId = session.client_reference_id;
    const customerEmail = session.customer_email;

    if (userId) {
      // Propose appropriate credit updates depending on transaction session metadata
      const upgradedTier = session.metadata?.tier === 'studio_max' ? 'STUDIO_MAX' : 'CREATOR_PRO';
      const addedCredits = upgradedTier === 'STUDIO_MAX' ? 500 : 150;

      await prisma.user.update({
        where: { id: userId },
        data: {
          subscriptionTier: upgradedTier,
          creditsRemaining: { increment: addedCredits }
        }
      });
      console.log(`Successfully upgraded user ${userId} to ${upgradedTier}`);
    }
  }

  res.json({ received: true });
});

export default router;

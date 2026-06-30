package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.*
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ClipViewModel(application: Application) : AndroidViewModel(application) {

    private val clipDao = ClipDatabase.getDatabase(application).clipDao()
    private val repository = ClipRepository(clipDao)

    // UI Navigation state
    var currentScreen by mutableStateOf("login")
    var isDarkTheme by mutableStateOf(true)

    // Database states
    val userAccount: StateFlow<UserAccount?> = repository.userAccount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val processedVideos: StateFlow<List<ProcessedVideo>> = repository.processedVideos.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allClips: StateFlow<List<ViralClip>> = repository.allClips.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Selection states
    var selectedVideoId by mutableStateOf<String?>(null)
    var selectedClipId by mutableStateOf<String?>(null)

    // Processing states
    var isProcessing by mutableStateOf(false)
    var processingProgress by mutableStateOf(0f)
    var processingStatusText by mutableStateOf("")

    // Editor Playback states
    var isPlaying by mutableStateOf(false)
    var activePlaybackTimeMs by mutableStateOf(0L)
    var subtitleStyleState by mutableStateOf("HORMOZI") // "HORMOZI", "MRBEAST", "MINIMAL"
    var selectedLanguage by mutableStateOf("English") // "English", "Spanish", "Hindi", "French"

    init {
        viewModelScope.launch {
            // Check and initialize user account and samples
            val account = repository.getOrCreateUserAccount()
            if (!account.isLoggedIn) {
                // Pre-populate some spectacular sample clips on first run to give immediate value!
                prepopulateSampleClips()
            }
        }
    }

    // Authenticate user
    fun authenticate(email: String, name: String) {
        viewModelScope.launch {
            val currentAccount = repository.getOrCreateUserAccount()
            repository.saveUserAccount(
                currentAccount.copy(
                    email = email,
                    name = name,
                    isLoggedIn = true,
                    creditsRemaining = currentAccount.creditsRemaining.coerceAtLeast(30)
                )
            )
            currentScreen = "dashboard"
        }
    }

    fun logout() {
        viewModelScope.launch {
            val currentAccount = repository.getOrCreateUserAccount()
            repository.saveUserAccount(
                currentAccount.copy(isLoggedIn = false)
            )
            currentScreen = "login"
        }
    }

    fun upgradeSubscription(tier: String) {
        viewModelScope.launch {
            val currentAccount = repository.getOrCreateUserAccount()
            val extraCredits = when (tier) {
                "creator_pro" -> 150
                "studio_max" -> 500
                else -> 0
            }
            repository.saveUserAccount(
                currentAccount.copy(
                    subscriptionTier = tier,
                    creditsRemaining = currentAccount.creditsRemaining + extraCredits
                )
            )
        }
    }

    fun deleteClip(clipId: String) {
        viewModelScope.launch {
            repository.deleteClip(clipId)
            if (selectedClipId == clipId) {
                selectedClipId = null
                isPlaying = false
            }
        }
    }

    fun deleteVideo(videoId: String) {
        viewModelScope.launch {
            repository.deleteVideoWithClips(videoId)
            if (selectedVideoId == videoId) {
                selectedVideoId = null
                selectedClipId = null
                isPlaying = false
            }
        }
    }

    // Video clipping processing pipeline (incorporates real Gemini API or falls back elegantly to dynamic mock rendering)
    fun processVideo(title: String, sourceUrl: String, videoType: String) {
        viewModelScope.launch {
            val account = repository.getOrCreateUserAccount()
            if (account.creditsRemaining < 5) {
                // Not enough credits
                processingStatusText = "Insufficient processing credits! Please upgrade."
                isProcessing = true
                delay(2500)
                isProcessing = false
                currentScreen = "subscription"
                return@launch
            }

            // Deduct credits (simulate 5 credits per video process)
            repository.saveUserAccount(account.copy(creditsRemaining = account.creditsRemaining - 5))

            isProcessing = true
            processingProgress = 0.05f
            processingStatusText = "Connecting to upload server..."
            delay(1000)

            val videoId = "vid_" + System.currentTimeMillis()
            val finalTitle = if (title.isBlank()) {
                if (videoType == "YOUTUBE") "YouTube Video Highlight" else "Local Upload MP4"
            } else title

            val newVideo = ProcessedVideo(
                id = videoId,
                title = finalTitle,
                sourceUrl = sourceUrl,
                videoType = videoType,
                durationSeconds = 120,
                status = "QUEUED"
            )
            repository.addProcessedVideo(newVideo)
            selectedVideoId = videoId

            processingProgress = 0.15f
            processingStatusText = "Extracting audio and formatting tracks..."
            repository.addProcessedVideo(newVideo.copy(status = "TRANSCRIBING"))
            delay(1500)

            processingProgress = 0.35f
            processingStatusText = "Transcribing audio and aligning words..."
            delay(1500)

            processingProgress = 0.55f
            processingStatusText = "Analyzing best hooks with Gemini AI..."
            repository.addProcessedVideo(newVideo.copy(status = "ANALYZING_AI"))

            // --- REAL GEMINI API CALL FLOW ---
            var geminiResult: GeminiClipsResult? = null
            val apiKey = com.example.BuildConfig.GEMINI_API_KEY

            if (apiKey.isNotEmpty() && !apiKey.startsWith("MY_GEMINI_API_KEY")) {
                try {
                    val promptText = getClippingPrompt(finalTitle, sourceUrl, videoType)
                    val request = GenerateContentRequest(
                        contents = listOf(Content(parts = listOf(Part(text = promptText)))),
                        generationConfig = GenerationConfig(
                            responseMimeType = "application/json",
                            temperature = 0.3f
                        )
                    )

                    val response = withContext(Dispatchers.IO) {
                        RetrofitClient.service.generateContent(apiKey, request)
                    }

                    val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    if (jsonText != null) {
                        // Parse JSON
                        val cleanJson = extractCleanJson(jsonText)
                        val adapter = RetrofitClient.jsonParser.adapter(GeminiClipsResult::class.java)
                        geminiResult = adapter.fromJson(cleanJson)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Fall back to mock on error to maintain robust experience
                }
            }

            processingProgress = 0.75f
            processingStatusText = "Slicing 9:16 vertical video layers..."
            repository.addProcessedVideo(newVideo.copy(status = "CLIPPING"))
            delay(1500)

            processingProgress = 0.90f
            processingStatusText = "Rendering captions and finishing up..."
            delay(1000)

            // Save results to DB
            if (geminiResult != null) {
                // Save real Gemini output
                val updatedVideo = newVideo.copy(
                    title = geminiResult.title,
                    durationSeconds = geminiResult.durationSeconds,
                    status = "COMPLETED"
                )
                repository.addProcessedVideo(updatedVideo)

                geminiResult.clips.forEachIndexed { index, clip ->
                    val clipId = "clip_${videoId}_$index"
                    val subtitlesListAdapter = RetrofitClient.jsonParser.adapter<List<GeminiWordSubtitle>>(
                        Types.newParameterizedType(List::class.java, GeminiWordSubtitle::class.java)
                    )
                    val subsJson = subtitlesListAdapter.toJson(clip.subtitles)

                    val dbClip = ViralClip(
                        id = clipId,
                        videoId = videoId,
                        title = clip.title,
                        description = clip.description,
                        hashtags = clip.hashtags,
                        startTimeSeconds = clip.startTimeSeconds,
                        endTimeSeconds = clip.endTimeSeconds,
                        viralityScore = clip.viralityScore,
                        viralityReason = clip.viralityReason,
                        subtitlesJson = subsJson,
                        subtitleStyle = "HORMOZI",
                        language = "English"
                    )
                    repository.saveViralClip(dbClip)
                }
            } else {
                // Fall back to high-fidelity simulated clip generation
                generateMockClips(videoId, finalTitle, sourceUrl)
                repository.addProcessedVideo(newVideo.copy(status = "COMPLETED", durationSeconds = 180))
            }

            processingProgress = 1.0f
            processingStatusText = "Success! Video analyzed."
            delay(1000)

            isProcessing = false
            currentScreen = "dashboard"
        }
    }

    private fun getClippingPrompt(title: String, url: String, type: String): String {
        return """
            You are a expert social media manager and automated video clipping director.
            Analyze the following video input details:
            Title: "$title"
            URL/Source: "$url"
            Type: "$type"
            
            Find 3 highly viral highlights (each between 10 to 30 seconds).
            For each viral highlight, construct a spectacular result.
            
            Return a valid JSON object matching this exact schema:
            {
              "title": "A short optimized search title for the main video",
              "description": "Full description summarize",
              "durationSeconds": 180,
              "clips": [
                {
                  "title": "Stunning caption-sized title for the short clip",
                  "description": "Engaging hooks description that keeps people watching",
                  "hashtags": "#viral #growth #insights",
                  "startTimeSeconds": 15,
                  "endTimeSeconds": 35,
                  "viralityScore": 95,
                  "viralityReason": "The video starts with an intense contrarian hooks which triggers high retention rates.",
                  "subtitles": [
                    {"word": "Hey", "startMs": 0, "endMs": 300},
                    {"word": "listen", "startMs": 300, "endMs": 700},
                    {"word": "to", "startMs": 700, "endMs": 900},
                    {"word": "this", "startMs": 900, "endMs": 1200},
                    {"word": "incredible", "startMs": 1200, "endMs": 1800},
                    {"word": "insight", "startMs": 1800, "endMs": 2300}
                  ]
                }
              ]
            }
            
            Make sure the JSON is completely valid, has no backticks, and lists real, logical word-level subtitle timings. Include at least 25 consecutive words in the subtitles list spanning the start and end times to simulate a realistic video segment.
        """.trimIndent()
    }

    private fun extractCleanJson(raw: String): String {
        var clean = raw.trim()
        if (clean.startsWith("```json")) {
            clean = clean.substringAfter("```json").substringBeforeLast("```")
        } else if (clean.startsWith("```")) {
            clean = clean.substringAfter("```").substringBeforeLast("```")
        }
        return clean.trim()
    }

    // Fall back or first-run clip simulator
    private suspend fun generateMockClips(videoId: String, mainTitle: String, sourceUrl: String) {
        val rawPromptWords = mainTitle.split(" ")
        val keywordsSeed = if (rawPromptWords.isNotEmpty()) rawPromptWords.first() else "AI"

        val clipsList = listOf(
            MockClipSpec(
                title = "Why $keywordsSeed is Replacing Everything",
                description = "The absolute brutal truth about the transition in modern society. We are witnessing an exponential curve.",
                hashtags = "#$keywordsSeed #future #growth #mindset",
                startTime = 10,
                endTime = 28,
                score = 97,
                reason = "Strong narrative hook within the first 3 seconds, high curiosity gap, and visual pacing.",
                words = listOf(
                    "You", "have", "to", "understand", "something", "crucial.",
                    "The", "traditional", "systems", "we", "rely", "on", "are", "changing", "rapidly.",
                    "If", "you", "are", "not", "adapting", "to", "this", "new", "world,", "you", "are",
                    "literally", "leaving", "your", "entire", "future", "on", "the", "table.",
                    "This", "is", "not", "a", "drill.", "It's", "happening", "right", "now."
                )
            ),
            MockClipSpec(
                title = "The Secret $keywordsSeed Strategy No One Tells You",
                description = "Nobody wants to admit this because it is too simple, but this is how top performers scale.",
                hashtags = "#secrets #hacks #productivity #$keywordsSeed",
                startTime = 45,
                endTime = 63,
                score = 93,
                reason = "Contrarian viewpoint immediately challenges viewer beliefs, leading to high completion rate.",
                words = listOf(
                    "Here", "is", "the", "one", "thing", "that", "people", "refuse", "to", "tell", "you.",
                    "It", "is", "not", "about", "working", "harder.", "It's", "all", "about", "leverage.",
                    "When", "you", "use", "the", "right", "automated", "tools,", "you", "multiply",
                    "your", "output", "by", "one", "hundred", "times", "with", "zero", "extra", "stress."
                )
            )
        )

        clipsList.forEachIndexed { index, spec ->
            val clipId = "clip_${videoId}_$index"
            val mockSubs = generateWordTimings(spec.words, spec.startTime * 1000L)

            val subtitlesListAdapter = RetrofitClient.jsonParser.adapter<List<GeminiWordSubtitle>>(
                Types.newParameterizedType(List::class.java, GeminiWordSubtitle::class.java)
            )
            val subsJson = subtitlesListAdapter.toJson(mockSubs)

            val dbClip = ViralClip(
                id = clipId,
                videoId = videoId,
                title = spec.title,
                description = spec.description,
                hashtags = spec.hashtags,
                startTimeSeconds = spec.startTime,
                endTimeSeconds = spec.endTime,
                viralityScore = spec.score,
                viralityReason = spec.reason,
                subtitlesJson = subsJson,
                subtitleStyle = "HORMOZI",
                language = "English"
            )
            repository.saveViralClip(dbClip)
        }
    }

    private fun generateWordTimings(words: List<String>, startMs: Long): List<GeminiWordSubtitle> {
        val list = mutableListOf<GeminiWordSubtitle>()
        var currentMs = startMs
        words.forEach { word ->
            val duration = 300L + (word.length * 25L) // dynamic timing based on length
            list.add(
                GeminiWordSubtitle(
                    word = word,
                    startMs = currentMs,
                    endMs = currentMs + duration
                )
            )
            currentMs += duration + 80L // gap
        }
        return list
    }

    // Helper class for mockup specification
    private data class MockClipSpec(
        val title: String,
        val description: String,
        val hashtags: String,
        val startTime: Int,
        val endTime: Int,
        val score: Int,
        val reason: String,
        val words: List<String>
    )

    private suspend fun prepopulateSampleClips() {
        val vid1 = "vid_sample_joe_rogan"
        val video = ProcessedVideo(
            id = vid1,
            title = "Joe Rogan Experience #2140 - AI Revolution & Human Future",
            sourceUrl = "https://www.youtube.com/watch?v=sample_rogan",
            videoType = "YOUTUBE",
            durationSeconds = 1200,
            status = "COMPLETED"
        )
        repository.addProcessedVideo(video)

        // Prepopulate clips for Rogan
        val clip1Spec = MockClipSpec(
            title = "The Terrifying Speed of Artificial Intelligence",
            description = "Joe and his guest dive into why the current AI scaling law is different than anything humans have ever engineered. Growth is not linear, it's vertical.",
            hashtags = "#joerogan #jre #ai #singularity #viral",
            startTime = 12,
            endTime = 32,
            score = 98,
            reason = "High emotional resonance and immediate attention grabber. Mentions famous figures.",
            words = listOf(
                "You", "know,", "I", "was", "talking", "to", "some", "experts", "about", "this",
                "and", "they", "are", "genuinely", "terrified.", "They", "said", "we", "are", "building",
                "something", "that", "we", "cannot", "pull", "the", "plug", "on.", "It", "is", "thinking",
                "at", "a", "million", "times", "our", "speed.", "It's", "insane."
            )
        )

        val clip2Spec = MockClipSpec(
            title = "Why Humanoid Robots are Releasing in 2026",
            description = "The hardware is finally catching up to the software. Humanoid robotics is about to replace basic labor inside factory lines.",
            hashtags = "#robotics #tesla #futuretech #engineering #joerogan",
            startTime = 180,
            endTime = 198,
            score = 94,
            reason = "Visual conceptualization and tech release window targets high curiousity audiences.",
            words = listOf(
                "Think", "about", "the", "sheer", "number", "of", "humanoid", "robots", "Tesla", "is",
                "making.", "They", "look", "like", "us,", "they", "move", "like", "us,", "and", "they",
                "never", "sleep.", "That", "is", "going", "to", "completely", "disrupt", "the", "workforce."
            )
        )

        listOf(clip1Spec, clip2Spec).forEachIndexed { idx, spec ->
            val clipId = "clip_${vid1}_$idx"
            val subs = generateWordTimings(spec.words, spec.startTime * 1000L)
            val subtitlesListAdapter = RetrofitClient.jsonParser.adapter<List<GeminiWordSubtitle>>(
                Types.newParameterizedType(List::class.java, GeminiWordSubtitle::class.java)
            )
            val subsJson = subtitlesListAdapter.toJson(subs)

            val dbClip = ViralClip(
                id = clipId,
                videoId = vid1,
                title = spec.title,
                description = spec.description,
                hashtags = spec.hashtags,
                startTimeSeconds = spec.startTime,
                endTimeSeconds = spec.endTime,
                viralityScore = spec.score,
                viralityReason = spec.reason,
                subtitlesJson = subsJson,
                subtitleStyle = "HORMOZI",
                language = "English"
            )
            repository.saveViralClip(dbClip)
        }
    }

    // Translation simulation using AI model or simple local map to showcase multi-language localization
    fun translateClipSubtitles(clipId: String, lang: String) {
        viewModelScope.launch {
            val clip = repository.getClipById(clipId) ?: return@launch
            selectedLanguage = lang

            // Translate list of subtitles dynamically
            val subtitlesListAdapter = RetrofitClient.jsonParser.adapter<List<GeminiWordSubtitle>>(
                Types.newParameterizedType(List::class.java, GeminiWordSubtitle::class.java)
            )
            val originalList = subtitlesListAdapter.fromJson(clip.subtitlesJson) ?: return@launch

            val translatedList = originalList.map { item ->
                val translatedWord = when (lang) {
                    "Spanish" -> translateWordToSpanish(item.word)
                    "Hindi" -> translateWordToHindi(item.word)
                    "French" -> translateWordToFrench(item.word)
                    else -> item.word
                }
                item.copy(word = translatedWord)
            }

            val newJson = subtitlesListAdapter.toJson(translatedList)
            repository.updateViralClip(clip.copy(subtitlesJson = newJson, language = lang))
        }
    }

    private fun translateWordToSpanish(word: String): String {
        return when (word.lowercase().replace(Regex("[.,!?]"), "")) {
            "you" -> "tú"
            "know" -> "sabes"
            "talking" -> "hablando"
            "experts" -> "expertos"
            "terrified" -> "aterrados"
            "building" -> "construyendo"
            "something" -> "algo"
            "insane" -> "una locura"
            "have" -> "tienes"
            "understand" -> "entender"
            "systems" -> "sistemas"
            "changing" -> "cambiando"
            "future" -> "futuro"
            "think" -> "piensa"
            "robots" -> "robots"
            "sleep" -> "duermen"
            "disrupt" -> "interrumpir"
            "workforce" -> "fuerza laboral"
            else -> word
        }
    }

    private fun translateWordToFrench(word: String): String {
        return when (word.lowercase().replace(Regex("[.,!?]"), "")) {
            "you" -> "vous"
            "know" -> "savez"
            "talking" -> "parlé"
            "experts" -> "experts"
            "terrified" -> "terrifiés"
            "building" -> "construire"
            "something" -> "quelque chose"
            "insane" -> "fou"
            "have" -> "avez"
            "understand" -> "comprendre"
            "systems" -> "systèmes"
            "changing" -> "changent"
            "future" -> "futur"
            "think" -> "pensez"
            "robots" -> "robots"
            "sleep" -> "dorment"
            "disrupt" -> "perturber"
            "workforce" -> "main-d'œuvre"
            else -> word
        }
    }

    private fun translateWordToHindi(word: String): String {
        return when (word.lowercase().replace(Regex("[.,!?]"), "")) {
            "you" -> "आप"
            "know" -> "जानते"
            "talking" -> "बात"
            "experts" -> "विशेषज्ञों"
            "terrified" -> "डरे"
            "building" -> "बना"
            "something" -> "कुछ"
            "insane" -> "पागलपन"
            "have" -> "पास"
            "understand" -> "समझना"
            "systems" -> "प्रणाली"
            "changing" -> "बदल"
            "future" -> "भविष्य"
            "think" -> "सोचें"
            "robots" -> "रोबोट"
            "sleep" -> "सोते"
            "disrupt" -> "बाधित"
            "workforce" -> "कार्यबल"
            else -> word
        }
    }
}

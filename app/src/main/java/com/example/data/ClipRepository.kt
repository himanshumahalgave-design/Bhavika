package com.example.data

import kotlinx.coroutines.flow.Flow

class ClipRepository(private val clipDao: ClipDao) {

    val userAccount: Flow<UserAccount?> = clipDao.getUserAccountFlow()
    val processedVideos: Flow<List<ProcessedVideo>> = clipDao.getProcessedVideosFlow()
    val allClips: Flow<List<ViralClip>> = clipDao.getAllClipsFlow()

    suspend fun getOrCreateUserAccount(): UserAccount {
        return clipDao.getUserAccount() ?: UserAccount().also {
            clipDao.insertUserAccount(it)
        }
    }

    suspend fun saveUserAccount(account: UserAccount) {
        clipDao.insertUserAccount(account)
    }

    suspend fun addProcessedVideo(video: ProcessedVideo) {
        clipDao.insertProcessedVideo(video)
    }

    fun getClipsForVideo(videoId: String): Flow<List<ViralClip>> {
        return clipDao.getClipsForVideoFlow(videoId)
    }

    suspend fun getClipById(clipId: String): ViralClip? {
        return clipDao.getClipById(clipId)
    }

    suspend fun saveViralClip(clip: ViralClip) {
        clipDao.insertViralClip(clip)
    }

    suspend fun updateViralClip(clip: ViralClip) {
        clipDao.updateViralClip(clip)
    }

    suspend fun deleteClip(clipId: String) {
        clipDao.deleteClip(clipId)
    }

    suspend fun deleteVideoWithClips(videoId: String) {
        clipDao.deleteVideo(videoId)
        clipDao.deleteClipsForVideo(videoId)
    }
}

package com.example.data

import androidx.annotation.DrawableRes

data class University(
    val id: String,
    val name: String,
    val shortName: String,
    val city: String,
    val domain: String,
    val studentCount: Int,
)

data class InterestCategory(
    val id: String,
    val name: String,
    val emoji: String,
    val tags: List<String>,
)

data class Student(
    val id: String,
    val displayName: String,
    val username: String,
    val initials: String,
    val avatarColorIndex: Int,
    val universityId: String,
    val universityName: String,
    val faculty: String,
    val department: String,
    val academicLevel: String,
    val bio: String,
    val interests: List<String>,
    val isVerified: Boolean = true,
    val isOnline: Boolean = false,
    val age: Int = 20,
    val mutualCount: Int = 0,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val isFollowing: Boolean = false,
    val showDatingBadge: Boolean = false,
)

enum class PostType(val label: String) {
    TEXT("Post"),
    IMAGE("Photo"),
    QUESTION("Question"),
    POLL("Poll"),
    ACADEMIC_REQUEST("Study Help"),
    DISCUSSION("Discussion"),
}

data class PollOption(
    val id: String,
    val text: String,
    val votes: Int,
)

data class PostComment(
    val id: String,
    val author: Student,
    val text: String,
    val timestamp: String,
    val likes: Int,
)

data class Post(
    val id: String,
    val author: Student,
    val type: PostType,
    val content: String,
    val timestamp: String,
    @DrawableRes val imageRes: Int? = null,
    val customImageUri: String? = null,
    val tags: List<String> = emptyList(),
    val audience: String = "My Campus",
    val pollOptions: List<PollOption> = emptyList(),
    val selectedPollOptionId: String? = null,
    val likeCount: Int = 0,
    val isLiked: Boolean = false,
    val repostCount: Int = 0,
    val isReposted: Boolean = false,
    val isSaved: Boolean = false,
    val comments: List<PostComment> = emptyList(),
    val communityId: String? = null,
    val communityName: String? = null,
)

data class CampusStory(
    val id: String,
    val student: Student,
    val label: String,
    val previewText: String,
    val isSeen: Boolean = false,
    val isLive: Boolean = false,
)

data class Community(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val memberCount: Int,
    val isPrivate: Boolean = false,
    val isJoined: Boolean = false,
    val tags: List<String> = emptyList(),
    @DrawableRes val coverRes: Int? = null,
    val activePostsToday: Int = 0,
    val announcements: List<String> = emptyList(),
    val rules: List<String> = listOf(
        "Be respectful and constructive with peers.",
        "Keep discussions relevant to the community topic.",
        "No spam, harassment, or academic dishonesty.",
    ),
)

data class ChatMessage(
    val id: String,
    val senderId: String,
    val text: String,
    val timestamp: String,
    val isRead: Boolean = true,
    val reaction: String? = null,
    val imageUri: String? = null,
)

data class Conversation(
    val id: String,
    val peer: Student,
    val messages: List<ChatMessage>,
    val unreadCount: Int = 0,
    val isRequest: Boolean = false,
    val isDatingMatch: Boolean = false,
    val lastUpdated: String,
)

data class DatingProfile(
    val id: String,
    val student: Student,
    val promptQuestion: String,
    val promptAnswer: String,
    val lookingFor: String,
    val compatibility: Int,
    @DrawableRes val photoRes: Int? = null,
    val isLikedByThem: Boolean = false,
    val isSecretCrushSent: Boolean = false,
    val isMatched: Boolean = false,
)

data class TutorProfile(
    val id: String,
    val student: Student,
    val subjects: List<String>,
    val rating: Double,
    val sessionsCompleted: Int,
    val rateLabel: String,
    val availability: String,
    val bio: String,
)

data class StudyGroup(
    val id: String,
    val courseCode: String,
    val title: String,
    val location: String,
    val schedule: String,
    val memberCount: Int,
    val maxMembers: Int,
    val isJoined: Boolean = false,
    val tags: List<String> = emptyList(),
)

data class CampusEvent(
    val id: String,
    val title: String,
    val organizer: String,
    val dateLabel: String,
    val timeLabel: String,
    val location: String,
    val category: String,
    val description: String,
    val attendeeCount: Int,
    val isAttending: Boolean = false,
    val isSaved: Boolean = false,
    @DrawableRes val bannerRes: Int? = null,
)

data class CampusAnnouncement(
    val id: String,
    val title: String,
    val department: String,
    val timestamp: String,
    val summary: String,
    val isPinned: Boolean = false,
)

enum class NotificationType(val label: String) {
    LIKE("Social"),
    COMMENT("Social"),
    CONNECTION("Social"),
    COMMUNITY("Communities"),
    EVENT("Campus"),
    DATING("Dating"),
    STREAK("Streaks"),
}

data class UniNotification(
    val id: String,
    val type: NotificationType,
    val title: String,
    val subtitle: String,
    val timestamp: String,
    val isUnread: Boolean = true,
    val groupLabel: String = "Today",
    val targetId: String? = null,
)

data class StreakChallenge(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val progress: Int,
    val goal: Int,
    val rewardLabel: String,
    val isCompleted: Boolean = false,
)

data class SafetyReport(
    val id: String,
    val targetName: String,
    val reason: String,
    val status: String,
    val timestamp: String,
)

data class PrivacyPreferences(
    val profileVisibility: String = "Campus Only",
    val allowMessageRequests: Boolean = true,
    val showOnlineStatus: Boolean = true,
    val showReadReceipts: Boolean = true,
    val datingEnabled: Boolean = false,
    val datingAgeVerified18Plus: Boolean = false,
    val datingShowOnCampusFeed: Boolean = false, // Always false by default per brief
    val datingMinAge: Int = 18,
    val datingMaxAge: Int = 25,
    val datingSameCampusOnly: Boolean = true,
    val pushLikesComments: Boolean = true,
    val pushCommunities: Boolean = true,
    val pushCampusEvents: Boolean = true,
    val pushDatingMatches: Boolean = true,
    val pushStreakReminders: Boolean = true,
)

enum class AppEntryState {
    ONBOARDING,
    AUTHENTICATED,
}

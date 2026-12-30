package com.example.data

import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * In-memory reactive repository backed by rich campus seed data for the frontend phase.
 * Designed so real REST / WebSocket / database sources can replace internals without changing UI.
 */
class UniRepository {
    val universities: List<University> = MockData.universities
    val interestCategories: List<InterestCategory> = MockData.interestCategories
    val faculties: List<String> = MockData.faculties
    val academicLevels: List<String> = MockData.academicLevels
    val trendingTopics: List<String> = MockData.trendingTopics

    private val _currentUser = MutableStateFlow(MockData.currentUser)
    val currentUser: StateFlow<Student> = _currentUser.asStateFlow()

    private val _students = MutableStateFlow(MockData.students)
    val students: StateFlow<List<Student>> = _students.asStateFlow()

    private val _stories = MutableStateFlow(MockData.stories)
    val stories: StateFlow<List<CampusStory>> = _stories.asStateFlow()

    private val _posts = MutableStateFlow(MockData.posts)
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    private val _communities = MutableStateFlow(MockData.communities)
    val communities: StateFlow<List<Community>> = _communities.asStateFlow()

    private val _conversations = MutableStateFlow(MockData.conversations)
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    private val _datingProfiles = MutableStateFlow(MockData.datingProfiles)
    val datingProfiles: StateFlow<List<DatingProfile>> = _datingProfiles.asStateFlow()

    private val _tutors = MutableStateFlow(MockData.tutors)
    val tutors: StateFlow<List<TutorProfile>> = _tutors.asStateFlow()

    private val _studyGroups = MutableStateFlow(MockData.studyGroups)
    val studyGroups: StateFlow<List<StudyGroup>> = _studyGroups.asStateFlow()

    private val _events = MutableStateFlow(MockData.campusEvents)
    val events: StateFlow<List<CampusEvent>> = _events.asStateFlow()

    val announcements: List<CampusAnnouncement> = MockData.announcements

    private val _notifications = MutableStateFlow(MockData.notifications)
    val notifications: StateFlow<List<UniNotification>> = _notifications.asStateFlow()

    private val _streakCount = MutableStateFlow(12)
    val streakCount: StateFlow<Int> = _streakCount.asStateFlow()

    private val _streakChallenges = MutableStateFlow(MockData.streakChallenges)
    val streakChallenges: StateFlow<List<StreakChallenge>> = _streakChallenges.asStateFlow()

    private val _blockedUserIds = MutableStateFlow<Set<String>>(emptySet())
    val blockedUserIds: StateFlow<Set<String>> = _blockedUserIds.asStateFlow()

    private val _reports = MutableStateFlow<List<SafetyReport>>(emptyList())
    val reports: StateFlow<List<SafetyReport>> = _reports.asStateFlow()

    private val _privacyPrefs = MutableStateFlow(PrivacyPreferences())
    val privacyPrefs: StateFlow<PrivacyPreferences> = _privacyPrefs.asStateFlow()

    fun updateProfile(
        displayName: String? = null,
        username: String? = null,
        bio: String? = null,
        university: University? = null,
        faculty: String? = null,
        department: String? = null,
        academicLevel: String? = null,
        interests: List<String>? = null,
        isVerified: Boolean? = null,
    ) {
        _currentUser.update { user ->
            val newName = displayName?.takeIf { it.isNotBlank() } ?: user.displayName
            val computedInitials = newName.trim().split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercase() }
                .ifBlank { user.initials }
            user.copy(
                displayName = newName,
                username = username?.takeIf { it.isNotBlank() } ?: user.username,
                initials = computedInitials,
                bio = bio ?: user.bio,
                universityId = university?.id ?: user.universityId,
                universityName = university?.name ?: user.universityName,
                faculty = faculty ?: user.faculty,
                department = department ?: user.department,
                academicLevel = academicLevel ?: user.academicLevel,
                interests = interests ?: user.interests,
                isVerified = isVerified ?: user.isVerified,
            )
        }
    }

    fun toggleLikePost(postId: String) {
        _posts.update { list ->
            list.map { post ->
                if (post.id == postId) {
                    val nowLiked = !post.isLiked
                    post.copy(
                        isLiked = nowLiked,
                        likeCount = (post.likeCount + if (nowLiked) 1 else -1).coerceAtLeast(0),
                    )
                } else post
            }
        }
    }

    fun toggleRepost(postId: String) {
        _posts.update { list ->
            list.map { post ->
                if (post.id == postId) {
                    val nowReposted = !post.isReposted
                    post.copy(
                        isReposted = nowReposted,
                        repostCount = (post.repostCount + if (nowReposted) 1 else -1).coerceAtLeast(0),
                    )
                } else post
            }
        }
    }

    fun toggleSavePost(postId: String) {
        _posts.update { list ->
            list.map { if (it.id == postId) it.copy(isSaved = !it.isSaved) else it }
        }
    }

    fun votePoll(postId: String, optionId: String) {
        _posts.update { list ->
            list.map { post ->
                if (post.id == postId && post.selectedPollOptionId == null) {
                    post.copy(
                        selectedPollOptionId = optionId,
                        pollOptions = post.pollOptions.map { opt ->
                            if (opt.id == optionId) opt.copy(votes = opt.votes + 1) else opt
                        },
                    )
                } else post
            }
        }
        incrementChallengeProgress("ch_2")
    }

    fun addComment(postId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val comment = PostComment(
            id = "c_${UUID.randomUUID()}",
            author = _currentUser.value,
            text = clean,
            timestamp = "Just now",
            likes = 0,
        )
        _posts.update { list ->
            list.map { if (it.id == postId) it.copy(comments = it.comments + comment) else it }
        }
        incrementChallengeProgress("ch_1")
    }

    fun createPost(
        type: PostType,
        content: String,
        tags: List<String>,
        audience: String,
        pollOptionTexts: List<String>,
        customImageUri: String?,
        communityId: String? = null,
        communityName: String? = null,
    ) {
        val pollOptions = if (type == PostType.POLL) {
            pollOptionTexts.map { it.trim() }.filter { it.isNotEmpty() }.mapIndexed { idx, txt ->
                PollOption("po_${UUID.randomUUID()}_$idx", txt, 0)
            }
        } else emptyList()

        val newPost = Post(
            id = "p_${UUID.randomUUID()}",
            author = _currentUser.value,
            type = type,
            content = content.trim(),
            timestamp = "Just now",
            customImageUri = customImageUri,
            tags = tags.ifEmpty { listOf("Campus Life") },
            audience = audience,
            pollOptions = pollOptions,
            communityId = communityId,
            communityName = communityName,
        )
        _posts.update { listOf(newPost) + it }
        _streakCount.update { it + 1 }
    }

    fun markStorySeen(storyId: String) {
        _stories.update { list ->
            list.map { if (it.id == storyId) it.copy(isSeen = true) else it }
        }
    }

    fun toggleFollowStudent(studentId: String) {
        var nowFollowing = false
        _students.update { list ->
            list.map { s ->
                if (s.id == studentId) {
                    nowFollowing = !s.isFollowing
                    s.copy(
                        isFollowing = nowFollowing,
                        followersCount = (s.followersCount + if (nowFollowing) 1 else -1).coerceAtLeast(0),
                    )
                } else s
            }
        }
        _currentUser.update { u ->
            u.copy(followingCount = (u.followingCount + if (nowFollowing) 1 else -1).coerceAtLeast(0))
        }
    }

    fun toggleJoinCommunity(communityId: String) {
        _communities.update { list ->
            list.map { c ->
                if (c.id == communityId) {
                    val joined = !c.isJoined
                    c.copy(
                        isJoined = joined,
                        memberCount = (c.memberCount + if (joined) 1 else -1).coerceAtLeast(1),
                    )
                } else c
            }
        }
    }

    fun createCommunity(name: String, category: String, description: String, isPrivate: Boolean, tags: List<String>) {
        val newCommunity = Community(
            id = "com_${UUID.randomUUID()}",
            name = name.trim(),
            category = category,
            description = description.trim(),
            memberCount = 1,
            isPrivate = isPrivate,
            isJoined = true,
            tags = tags.ifEmpty { listOf(category) },
            coverRes = R.drawable.img_campus_hero,
            activePostsToday = 1,
        )
        _communities.update { listOf(newCommunity) + it }
    }

    fun ensureConversationWith(peer: Student, isDating: Boolean = false): String {
        val existing = _conversations.value.find { it.peer.id == peer.id && it.isDatingMatch == isDating }
        if (existing != null) return existing.id
        val id = "conv_${UUID.randomUUID()}"
        val conv = Conversation(
            id = id,
            peer = peer,
            messages = if (isDating) {
                listOf(ChatMessage("m_intro_$id", peer.id, "You matched in Campus Dating! Send a thoughtful opener.", "Just now"))
            } else emptyList(),
            isDatingMatch = isDating,
            lastUpdated = "Now",
        )
        _conversations.update { listOf(conv) + it }
        return id
    }

    fun sendMessage(conversationId: String, text: String, imageUri: String? = null) {
        val clean = text.trim()
        if (clean.isEmpty() && imageUri == null) return
        val msg = ChatMessage(
            id = "m_${UUID.randomUUID()}",
            senderId = _currentUser.value.id,
            text = clean,
            timestamp = "Now",
            isRead = true,
            imageUri = imageUri,
        )
        _conversations.update { list ->
            list.map { conv ->
                if (conv.id == conversationId) {
                    conv.copy(
                        messages = conv.messages + msg,
                        lastUpdated = "Now",
                        isRequest = false,
                        unreadCount = 0,
                    )
                } else conv
            }
        }
    }

    fun reactToMessage(conversationId: String, messageId: String, emoji: String) {
        _conversations.update { list ->
            list.map { conv ->
                if (conv.id == conversationId) {
                    conv.copy(
                        messages = conv.messages.map { m ->
                            if (m.id == messageId) m.copy(reaction = if (m.reaction == emoji) null else emoji) else m
                        },
                    )
                } else conv
            }
        }
    }

    fun acceptMessageRequest(conversationId: String) {
        _conversations.update { list ->
            list.map { if (it.id == conversationId) it.copy(isRequest = false, unreadCount = 0) else it }
        }
    }

    fun declineMessageRequest(conversationId: String) {
        _conversations.update { list -> list.filterNot { it.id == conversationId } }
    }

    fun markConversationRead(conversationId: String) {
        _conversations.update { list ->
            list.map { if (it.id == conversationId) it.copy(unreadCount = 0) else it }
        }
    }

    fun likeDatingProfile(profileId: String, isSecretCrush: Boolean = false): DatingProfile? {
        var matched: DatingProfile? = null
        _datingProfiles.update { list ->
            list.map { dp ->
                if (dp.id == profileId) {
                    val becomesMatch = dp.isLikedByThem
                    val updated = dp.copy(
                        isSecretCrushSent = isSecretCrush || dp.isSecretCrushSent,
                        isMatched = becomesMatch || dp.isMatched,
                    )
                    if (becomesMatch) matched = updated
                    updated
                } else dp
            }
        }
        matched?.let { match ->
            ensureConversationWith(match.student, isDating = true)
            _notifications.update { list ->
                listOf(
                    UniNotification(
                        id = "n_${UUID.randomUUID()}",
                        type = NotificationType.DATING,
                        title = "New mutual match!",
                        subtitle = "You and ${match.student.displayName} liked each other in Campus Dating.",
                        timestamp = "Just now",
                        isUnread = true,
                        groupLabel = "Today",
                    ),
                ) + list
            }
        }
        return matched
    }

    fun passDatingProfile(profileId: String) {
        _datingProfiles.update { list ->
            val target = list.find { it.id == profileId }
            if (target != null) list.filterNot { it.id == profileId } + target else list
        }
    }

    fun toggleJoinStudyGroup(groupId: String) {
        _studyGroups.update { list ->
            list.map { g ->
                if (g.id == groupId) {
                    val joined = !g.isJoined
                    g.copy(
                        isJoined = joined,
                        memberCount = (g.memberCount + if (joined) 1 else -1).coerceIn(1, g.maxMembers),
                    )
                } else g
            }
        }
        incrementChallengeProgress("ch_3")
    }

    fun toggleEventAttending(eventId: String) {
        _events.update { list ->
            list.map { e ->
                if (e.id == eventId) {
                    val attending = !e.isAttending
                    e.copy(
                        isAttending = attending,
                        attendeeCount = (e.attendeeCount + if (attending) 1 else -1).coerceAtLeast(0),
                    )
                } else e
            }
        }
        incrementChallengeProgress("ch_3")
    }

    fun toggleEventSaved(eventId: String) {
        _events.update { list ->
            list.map { if (it.id == eventId) it.copy(isSaved = !it.isSaved) else it }
        }
    }

    fun createEvent(title: String, dateLabel: String, timeLabel: String, location: String, category: String, description: String) {
        val ev = CampusEvent(
            id = "ev_${UUID.randomUUID()}",
            title = title.trim(),
            organizer = _currentUser.value.displayName,
            dateLabel = dateLabel.ifBlank { "Next Week" },
            timeLabel = timeLabel.ifBlank { "5:00 PM" },
            location = location.ifBlank { "Student Union" },
            category = category,
            description = description.trim(),
            attendeeCount = 1,
            isAttending = true,
            bannerRes = R.drawable.img_campus_event,
        )
        _events.update { listOf(ev) + it }
    }

    fun markAllNotificationsRead() {
        _notifications.update { list -> list.map { it.copy(isUnread = false) } }
    }

    fun blockUser(studentId: String) {
        _blockedUserIds.update { it + studentId }
    }

    fun unblockUser(studentId: String) {
        _blockedUserIds.update { it - studentId }
    }

    fun submitReport(targetName: String, reason: String) {
        val report = SafetyReport(
            id = "rep_${UUID.randomUUID()}",
            targetName = targetName,
            reason = reason,
            status = "Under Review",
            timestamp = "Just now",
        )
        _reports.update { listOf(report) + it }
    }

    fun updatePrivacy(transform: (PrivacyPreferences) -> PrivacyPreferences) {
        _privacyPrefs.update(transform)
    }

    private fun incrementChallengeProgress(challengeId: String) {
        _streakChallenges.update { list ->
            list.map { ch ->
                if (ch.id == challengeId && !ch.isCompleted) {
                    val next = (ch.progress + 1).coerceAtMost(ch.goal)
                    val done = next >= ch.goal
                    if (done) _streakCount.update { it + 1 }
                    ch.copy(progress = next, isCompleted = done)
                } else ch
            }
        }
    }
}

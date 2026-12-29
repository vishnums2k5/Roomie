package com.roomie.app.data.repository

import com.roomie.app.data.local.RoomieLocalDatabase
import com.roomie.app.data.seed.RoomieSeedData
import com.roomie.app.domain.model.BlockRecord
import com.roomie.app.domain.model.ChatMessage
import com.roomie.app.domain.model.ExpenseCategory
import com.roomie.app.domain.model.ExpenseSplit
import com.roomie.app.domain.model.FlatExpense
import com.roomie.app.domain.model.FlatGroup
import com.roomie.app.domain.model.Gender
import com.roomie.app.domain.model.HouseRuleItem
import com.roomie.app.domain.model.MatchRecord
import com.roomie.app.domain.model.MatchSource
import com.roomie.app.domain.model.MatchStatus
import com.roomie.app.domain.model.MeetupPayload
import com.roomie.app.domain.model.MeetupStatus
import com.roomie.app.domain.model.MessageType
import com.roomie.app.domain.model.OccupationType
import com.roomie.app.domain.model.RenterIntent
import com.roomie.app.domain.model.ReportRecord
import com.roomie.app.domain.model.RoomListing
import com.roomie.app.domain.model.RoomRequest
import com.roomie.app.domain.model.RoomRequestStatus
import com.roomie.app.domain.model.RoomStatus
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.SwipeDirection
import com.roomie.app.domain.model.SwipeRecord
import com.roomie.app.domain.model.UserProfile
import com.roomie.app.domain.model.VerificationStatus
import com.roomie.app.domain.model.WishlistItem
import com.roomie.app.domain.model.WishlistTargetType
import com.roomie.app.domain.repository.RoomieRepository
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class LocalRoomieRepository(
  private val db: RoomieLocalDatabase,
) : RoomieRepository {

  private val mutex = Mutex()
  private val _state = MutableStateFlow(loadOrSeedInitial())
  override val state: StateFlow<RoomieAppState> = _state.asStateFlow()

  private fun loadOrSeedInitial(): RoomieAppState {
    val existing = db.loadState()
    if (existing != null && existing.users.isNotEmpty()) return existing
    val seeded = RoomieSeedData.createInitialState(loggedInUserId = null)
    db.saveState(seeded)
    return seeded
  }

  private suspend fun mutate(
    eventType: String? = null,
    transform: (RoomieAppState) -> RoomieAppState,
  ): RoomieAppState = mutex.withLock {
    val next = transform(_state.value)
    _state.value = next
    withContext(Dispatchers.IO) {
      db.saveState(next)
      if (eventType != null) {
        db.logEvent(eventType, next.currentUserId, "ok")
      }
    }
    next
  }

  override suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> {
    val normalized = email.trim().lowercase()
    val user = _state.value.users.firstOrNull { it.email.lowercase() == normalized }
      ?: return Result.failure(IllegalArgumentException("No account found for $normalized"))
    if (user.passwordHash.isNotBlank() && user.passwordHash != password) {
      return Result.failure(IllegalArgumentException("Incorrect password. Tip: demo password is \"roomie123\"."))
    }
    mutate("SIGN_IN") { it.copy(currentUserId = user.id) }
    return Result.success(user)
  }

  override suspend fun signInDemoAccount(userId: String): Result<UserProfile> {
    val user = _state.value.users.firstOrNull { it.id == userId }
      ?: return Result.failure(IllegalArgumentException("Demo user not found"))
    mutate("DEMO_SIGN_IN") { it.copy(currentUserId = user.id) }
    return Result.success(user)
  }

  override suspend fun signUp(email: String, password: String, fullName: String): Result<UserProfile> {
    val normalized = email.trim().lowercase()
    if (!normalized.contains("@") || !normalized.contains(".")) {
      return Result.failure(IllegalArgumentException("Enter a valid email address."))
    }
    if (password.length < 6) {
      return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
    }
    if (_state.value.users.any { it.email.lowercase() == normalized }) {
      return Result.failure(IllegalArgumentException("An account already exists with this email."))
    }
    val newUser = UserProfile(
      id = "u_${UUID.randomUUID().toString().take(8)}",
      email = normalized,
      passwordHash = password,
      fullName = fullName.trim().ifBlank { "New Roomie" },
      age = 22,
      gender = Gender.PREFER_NOT_TO_SAY,
      bio = "",
      occupationType = OccupationType.STUDENT,
      organizationName = "",
      intent = RenterIntent.LOOKING_FOR_ROOM,
      city = "Kochi",
      preferredLocalities = listOf("Kakkanad (Infopark)"),
      budgetMin = 7000,
      budgetMax = 13000,
      photoUrls = listOf("roomie://avatar/$normalized"),
      onboardingCompleted = false,
    )
    mutate("SIGN_UP") { current ->
      current.copy(
        currentUserId = newUser.id,
        users = current.users + newUser,
      )
    }
    return Result.success(newUser)
  }

  override suspend fun signOut() {
    mutate("SIGN_OUT") { it.copy(currentUserId = null) }
  }

  override suspend fun saveProfile(profile: UserProfile) {
    mutate("SAVE_PROFILE") { current ->
      val updatedUsers = current.users.map { if (it.id == profile.id) profile else it }
      current.copy(users = updatedUsers)
    }
  }

  override suspend fun togglePaused(paused: Boolean) {
    val me = _state.value.currentUser ?: return
    saveProfile(me.copy(isPaused = paused))
  }

  override suspend fun toggleWomenOnlyMode(enabled: Boolean) {
    val me = _state.value.currentUser ?: return
    saveProfile(me.copy(womenOnlyMode = enabled))
  }

  override suspend fun setDarkModeOverride(darkMode: Boolean?) {
    mutate { it.copy(darkModeOverride = darkMode) }
  }

  override suspend fun recordSwipe(
    targetUserId: String,
    direction: SwipeDirection,
    compatibilityScore: Int,
  ): MatchRecord? {
    val meId = _state.value.currentUserId ?: return null
    var createdMatch: MatchRecord? = null
    mutate("SWIPE_$direction") { current ->
      val filteredSwipes = current.swipes.filterNot { it.swiperId == meId && it.targetId == targetUserId }
      val newSwipe = SwipeRecord(meId, targetUserId, direction)
      val updatedSwipes = filteredSwipes + newSwipe

      if (direction == SwipeDirection.LIKE) {
        val reciprocal = updatedSwipes.any {
          it.swiperId == targetUserId && it.targetId == meId && it.direction == SwipeDirection.LIKE
        }
        if (reciprocal) {
          val (a, b) = if (meId < targetUserId) meId to targetUserId else targetUserId to meId
          val existing = current.matches.firstOrNull { it.userAId == a && it.userBId == b }
          if (existing != null) {
            val reactivated = existing.copy(status = MatchStatus.ACTIVE, compatibilityScore = compatibilityScore)
            createdMatch = reactivated
            current.copy(
              swipes = updatedSwipes,
              matches = current.matches.map { if (it.id == existing.id) reactivated else it },
            )
          } else {
            val hostRoom = current.rooms.firstOrNull {
              (it.hostId == meId || it.hostId == targetUserId) && it.status == RoomStatus.AVAILABLE
            }
            val match = MatchRecord(
              id = "m_${UUID.randomUUID().toString().take(8)}",
              userAId = a,
              userBId = b,
              source = MatchSource.SWIPE,
              roomId = hostRoom?.id,
              compatibilityScore = compatibilityScore,
            )
            createdMatch = match
            current.copy(swipes = updatedSwipes, matches = current.matches + match)
          }
        } else {
          current.copy(swipes = updatedSwipes)
        }
      } else {
        current.copy(swipes = updatedSwipes)
      }
    }
    return createdMatch
  }

  override suspend fun undoLastPass(targetUserId: String) {
    val meId = _state.value.currentUserId ?: return
    mutate("UNDO_PASS") { current ->
      current.copy(
        swipes = current.swipes.filterNot {
          it.swiperId == meId && it.targetId == targetUserId && it.direction == SwipeDirection.PASS
        },
      )
    }
  }

  override suspend fun toggleWishlist(targetType: WishlistTargetType, targetId: String) {
    val meId = _state.value.currentUserId ?: return
    mutate("TOGGLE_WISHLIST") { current ->
      val exists = current.wishlists.any {
        it.userId == meId && it.targetType == targetType && it.targetId == targetId
      }
      val next = if (exists) {
        current.wishlists.filterNot {
          it.userId == meId && it.targetType == targetType && it.targetId == targetId
        }
      } else {
        current.wishlists + WishlistItem(meId, targetType, targetId)
      }
      current.copy(wishlists = next)
    }
  }

  override suspend fun upsertRoom(room: RoomListing) {
    mutate("UPSERT_ROOM") { current ->
      val exists = current.rooms.any { it.id == room.id }
      val nextRooms = if (exists) {
        current.rooms.map { if (it.id == room.id) room else it }
      } else {
        listOf(room) + current.rooms
      }
      current.copy(rooms = nextRooms)
    }
  }

  override suspend fun markRoomFilled(roomId: String) {
    mutate("MARK_ROOM_FILLED") { current ->
      current.copy(
        rooms = current.rooms.map { if (it.id == roomId) it.copy(status = RoomStatus.FILLED) else it },
      )
    }
  }

  override suspend fun requestRoom(roomId: String, introNote: String) {
    val meId = _state.value.currentUserId ?: return
    mutate("REQUEST_ROOM") { current ->
      if (current.roomRequests.any { it.roomId == roomId && it.seekerId == meId }) {
        return@mutate current
      }
      val req = RoomRequest(
        id = "req_${UUID.randomUUID().toString().take(8)}",
        roomId = roomId,
        seekerId = meId,
        introNote = introNote.trim(),
      )
      current.copy(roomRequests = listOf(req) + current.roomRequests)
    }
  }

  override suspend fun acceptRoomRequest(requestId: String, compatibilityScore: Int): MatchRecord? {
    var createdMatch: MatchRecord? = null
    mutate("ACCEPT_ROOM_REQUEST") { current ->
      val req = current.roomRequests.firstOrNull { it.id == requestId } ?: return@mutate current
      val room = current.rooms.firstOrNull { it.id == req.roomId } ?: return@mutate current
      val updatedRequests = current.roomRequests.map {
        if (it.id == requestId) it.copy(status = RoomRequestStatus.ACCEPTED) else it
      }
      val (a, b) = if (room.hostId < req.seekerId) room.hostId to req.seekerId else req.seekerId to room.hostId
      val existing = current.matches.firstOrNull { it.userAId == a && it.userBId == b }
      val nextMatches = if (existing != null) {
        val updated = existing.copy(status = MatchStatus.ACTIVE, roomId = room.id, compatibilityScore = compatibilityScore)
        createdMatch = updated
        current.matches.map { if (it.id == existing.id) updated else it }
      } else {
        val newMatch = MatchRecord(
          id = "m_${UUID.randomUUID().toString().take(8)}",
          userAId = a,
          userBId = b,
          source = MatchSource.ROOM_REQUEST,
          roomId = room.id,
          compatibilityScore = compatibilityScore,
        )
        createdMatch = newMatch
        listOf(newMatch) + current.matches
      }
      current.copy(roomRequests = updatedRequests, matches = nextMatches)
    }
    return createdMatch
  }

  override suspend fun declineRoomRequest(requestId: String) {
    mutate("DECLINE_ROOM_REQUEST") { current ->
      current.copy(
        roomRequests = current.roomRequests.map {
          if (it.id == requestId) it.copy(status = RoomRequestStatus.DECLINED) else it
        },
      )
    }
  }

  override suspend fun sendTextMessage(matchId: String, body: String): ChatMessage? {
    val meId = _state.value.currentUserId ?: return null
    val clean = body.trim()
    if (clean.isEmpty()) return null
    val msg = ChatMessage(
      id = "msg_${UUID.randomUUID().toString().take(8)}",
      matchId = matchId,
      senderId = meId,
      type = MessageType.TEXT,
      body = clean,
      isRead = true,
    )
    appendMessage(msg)
    return msg
  }

  override suspend fun sendImageMessage(matchId: String, mediaUrl: String, caption: String): ChatMessage? {
    val meId = _state.value.currentUserId ?: return null
    val msg = ChatMessage(
      id = "msg_${UUID.randomUUID().toString().take(8)}",
      matchId = matchId,
      senderId = meId,
      type = MessageType.IMAGE,
      body = caption.ifBlank { "Shared a photo" },
      mediaUrl = mediaUrl,
      isRead = true,
    )
    appendMessage(msg)
    return msg
  }

  override suspend fun sendMeetupCard(matchId: String, meetup: MeetupPayload): ChatMessage? {
    val meId = _state.value.currentUserId ?: return null
    val msg = ChatMessage(
      id = "msg_${UUID.randomUUID().toString().take(8)}",
      matchId = matchId,
      senderId = meId,
      type = MessageType.MEETUP_CARD,
      body = "Proposed ${meetup.meetupType.label} on ${meetup.dateLabel}",
      meetup = meetup,
      isRead = true,
    )
    appendMessage(msg)
    return msg
  }

  private suspend fun appendMessage(msg: ChatMessage) {
    mutate("SEND_MESSAGE") { current ->
      current.copy(
        messages = current.messages + msg,
        matches = current.matches.map {
          if (it.id == msg.matchId) it.copy(lastMessageAtMillis = msg.createdAtMillis) else it
        },
      )
    }
  }

  override suspend fun updateMeetupStatus(messageId: String, status: MeetupStatus) {
    mutate("UPDATE_MEETUP_$status") { current ->
      current.copy(
        messages = current.messages.map { msg ->
          if (msg.id == messageId && msg.meetup != null) {
            msg.copy(meetup = msg.meetup.copy(status = status))
          } else {
            msg
          }
        },
      )
    }
  }

  override suspend fun markMatchRead(matchId: String) {
    val meId = _state.value.currentUserId ?: return
    mutate { current ->
      current.copy(
        messages = current.messages.map { msg ->
          if (msg.matchId == matchId && msg.senderId != meId && !msg.isRead) {
            msg.copy(isRead = true)
          } else {
            msg
          }
        },
      )
    }
  }

  override suspend fun unmatch(matchId: String) {
    mutate("UNMATCH") { current ->
      current.copy(
        matches = current.matches.map {
          if (it.id == matchId) it.copy(status = MatchStatus.UNMATCHED) else it
        },
      )
    }
  }

  override suspend fun verifyWorkOrCampusEmail(workEmail: String): Result<String> {
    val me = _state.value.currentUser ?: return Result.failure(IllegalStateException("Not logged in"))
    val clean = workEmail.trim().lowercase()
    val domain = clean.substringAfter("@", "")
    val genericDomains = setOf("gmail.com", "yahoo.com", "hotmail.com", "outlook.com", "icloud.com")
    if (!clean.contains("@") || !domain.contains(".")) {
      return Result.failure(IllegalArgumentException("Enter a valid campus or corporate email."))
    }
    if (domain in genericDomains) {
      return Result.failure(IllegalArgumentException("Use a college (.ac.in/.edu) or company email, not $domain."))
    }
    saveProfile(me.copy(emailVerifiedBadge = true, verifiedDomain = domain))
    return Result.success(domain)
  }

  override suspend fun submitIdVerification(documentUri: String) {
    val me = _state.value.currentUser ?: return
    saveProfile(me.copy(idVerificationStatus = VerificationStatus.PENDING, idDocumentUri = documentUri))
  }

  override suspend fun approvePendingIdVerificationForDemo() {
    val me = _state.value.currentUser ?: return
    saveProfile(me.copy(idVerificationStatus = VerificationStatus.VERIFIED))
  }

  override suspend fun saveEmergencyContact(name: String, phone: String) {
    val me = _state.value.currentUser ?: return
    saveProfile(me.copy(emergencyContactName = name.trim(), emergencyContactPhone = phone.trim()))
  }

  override suspend fun blockUser(targetUserId: String) {
    val meId = _state.value.currentUserId ?: return
    mutate("BLOCK_USER") { current ->
      val updatedBlocks = if (current.blocks.any { it.blockerId == meId && it.blockedId == targetUserId }) {
        current.blocks
      } else {
        current.blocks + BlockRecord(meId, targetUserId)
      }
      val updatedMatches = current.matches.map { match ->
        val involvesPair = (match.userAId == meId && match.userBId == targetUserId) ||
          (match.userBId == meId && match.userAId == targetUserId)
        if (involvesPair) match.copy(status = MatchStatus.UNMATCHED) else match
      }
      current.copy(blocks = updatedBlocks, matches = updatedMatches)
    }
  }

  override suspend fun unblockUser(targetUserId: String) {
    val meId = _state.value.currentUserId ?: return
    mutate("UNBLOCK_USER") { current ->
      current.copy(blocks = current.blocks.filterNot { it.blockerId == meId && it.blockedId == targetUserId })
    }
  }

  override suspend fun submitReport(targetType: String, targetId: String, reason: String, details: String) {
    val meId = _state.value.currentUserId ?: return
    mutate("REPORT_$targetType") { current ->
      val report = ReportRecord(
        id = "rep_${UUID.randomUUID().toString().take(8)}",
        reporterId = meId,
        targetType = targetType,
        targetId = targetId,
        reason = reason,
        details = details.trim(),
      )
      current.copy(reports = listOf(report) + current.reports)
    }
  }

  override suspend fun createFlatGroup(
    name: String,
    city: String,
    locality: String,
    monthlyRent: Int,
    invitedUserIds: List<String>,
  ): FlatGroup {
    val meId = _state.value.currentUserId ?: error("Not logged in")
    val flatId = "flat_${UUID.randomUUID().toString().take(8)}"
    val joinCode = "RM${UUID.randomUUID().toString().uppercase().take(4)}"
    val members = (listOf(meId) + invitedUserIds).distinct()
    val flat = FlatGroup(
      id = flatId,
      name = name.trim(),
      city = city,
      locality = locality,
      monthlyRent = monthlyRent,
      joinCode = joinCode,
      memberIds = members,
      createdByUserId = meId,
    )
    mutate("CREATE_FLAT") { current ->
      current.copy(
        flatGroups = listOf(flat) + current.flatGroups,
        houseRules = current.houseRules + RoomieSeedData.defaultHouseRules(flatId, listOf(meId)),
        moveInItems = current.moveInItems + RoomieSeedData.defaultMoveInItems(flatId, city),
      )
    }
    return flat
  }

  override suspend fun joinFlatByCode(joinCode: String): Result<FlatGroup> {
    val meId = _state.value.currentUserId ?: return Result.failure(IllegalStateException("Not logged in"))
    val normalized = joinCode.trim().uppercase().replace("-", "")
    val flat = _state.value.flatGroups.firstOrNull {
      it.joinCode.uppercase().replace("-", "") == normalized
    } ?: return Result.failure(IllegalArgumentException("No flat found for join code $joinCode. Try RM4K9A."))
    val updatedFlat = flat.copy(memberIds = (flat.memberIds + meId).distinct())
    mutate("JOIN_FLAT") { current ->
      current.copy(flatGroups = current.flatGroups.map { if (it.id == flat.id) updatedFlat else it })
    }
    return Result.success(updatedFlat)
  }

  override suspend fun addExpense(
    flatId: String,
    title: String,
    category: ExpenseCategory,
    amountInr: Double,
    paidByUserId: String,
    splits: List<ExpenseSplit>,
  ) {
    val expense = FlatExpense(
      id = "exp_${UUID.randomUUID().toString().take(8)}",
      flatId = flatId,
      title = title.trim(),
      category = category,
      amountInr = amountInr,
      paidByUserId = paidByUserId,
      splits = splits.map { split ->
        if (split.userId == paidByUserId) split.copy(isSettled = true) else split
      },
    )
    mutate("ADD_EXPENSE") { current ->
      current.copy(expenses = listOf(expense) + current.expenses)
    }
  }

  override suspend fun settleAllBetween(flatId: String, fromUserId: String, toUserId: String) {
    mutate("SETTLE_EXPENSE") { current ->
      val updatedExpenses = current.expenses.map { expense ->
        if (expense.flatId != flatId) {
          expense
        } else {
          val updatedSplits = expense.splits.map { split ->
            val direct = expense.paidByUserId == toUserId && split.userId == fromUserId
            val inverse = expense.paidByUserId == fromUserId && split.userId == toUserId
            if (direct || inverse) split.copy(isSettled = true) else split
          }
          expense.copy(splits = updatedSplits)
        }
      }
      current.copy(expenses = updatedExpenses)
    }
  }

  override suspend fun toggleHouseRuleAgreement(ruleId: String) {
    val meId = _state.value.currentUserId ?: return
    mutate("TOGGLE_RULE") { current ->
      current.copy(
        houseRules = current.houseRules.map { rule ->
          if (rule.id != ruleId) {
            rule
          } else {
            val nextAgreed = if (meId in rule.agreedUserIds) {
              rule.agreedUserIds - meId
            } else {
              rule.agreedUserIds + meId
            }
            rule.copy(agreedUserIds = nextAgreed)
          }
        },
      )
    }
  }

  override suspend fun addHouseRule(flatId: String, title: String, description: String) {
    val meId = _state.value.currentUserId ?: return
    val item = HouseRuleItem(
      id = "hr_${UUID.randomUUID().toString().take(8)}",
      flatId = flatId,
      title = title.trim(),
      description = description.trim(),
      agreedUserIds = listOf(meId),
    )
    mutate("ADD_RULE") { current ->
      current.copy(houseRules = current.houseRules + item)
    }
  }

  override suspend fun toggleMoveInItem(itemId: String) {
    mutate("TOGGLE_MOVE_IN") { current ->
      current.copy(
        moveInItems = current.moveInItems.map { item ->
          if (item.id == itemId) item.copy(isCompleted = !item.isCompleted) else item
        },
      )
    }
  }

  override suspend fun attachMoveInPhoto(itemId: String, photoUri: String) {
    mutate("ATTACH_MOVE_IN_PHOTO") { current ->
      current.copy(
        moveInItems = current.moveInItems.map { item ->
          if (item.id == itemId) item.copy(photoUri = photoUri, isCompleted = true) else item
        },
      )
    }
  }

  override suspend fun resetDemoData() {
    val currentId = _state.value.currentUserId
    mutate("RESET_DEMO") {
      RoomieSeedData.createInitialState(loggedInUserId = currentId)
    }
  }
}

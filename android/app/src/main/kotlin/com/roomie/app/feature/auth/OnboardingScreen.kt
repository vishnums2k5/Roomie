package com.roomie.app.feature.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.DoubleBezelCard
import com.roomie.app.core.components.RoomieCircleIconButton
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomiePrimaryButton
import com.roomie.app.core.motion.RoomieMotion
import com.roomie.app.core.motion.roomieBouncyClick
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.model.Dealbreakers
import com.roomie.app.domain.model.DrinkingHabit
import com.roomie.app.domain.model.FoodPreference
import com.roomie.app.domain.model.Gender
import com.roomie.app.domain.model.GenderPreference
import com.roomie.app.domain.model.GuestPolicy
import com.roomie.app.domain.model.OccupationType
import com.roomie.app.domain.model.PetPreference
import com.roomie.app.domain.model.PromptAnswer
import com.roomie.app.domain.model.RenterIntent
import com.roomie.app.domain.model.RoomieCatalog
import com.roomie.app.domain.model.SleepSchedule
import com.roomie.app.domain.model.SmokingHabit
import com.roomie.app.domain.model.SocialEnergy
import com.roomie.app.domain.model.UserProfile
import com.roomie.app.domain.model.WorkRoutine
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
  initialProfile: UserProfile,
  isEditingExisting: Boolean = false,
  onFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()
  val extended = RoomieTheme.extendedColors

  var step by rememberSaveable { mutableIntStateOf(1) }
  var fullName by rememberSaveable { mutableStateOf(initialProfile.fullName) }
  var age by rememberSaveable { mutableIntStateOf(initialProfile.age.coerceAtLeast(18)) }
  var gender by rememberSaveable { mutableStateOf(initialProfile.gender) }
  var occupationType by rememberSaveable { mutableStateOf(initialProfile.occupationType) }
  var orgName by rememberSaveable { mutableStateOf(initialProfile.organizationName) }
  var photoUri by rememberSaveable {
    mutableStateOf(initialProfile.photoUrls.firstOrNull() ?: "roomie://avatar/${initialProfile.email}")
  }

  var intent by rememberSaveable { mutableStateOf(initialProfile.intent) }
  var city by rememberSaveable { mutableStateOf(initialProfile.city) }
  var selectedLocalities by remember {
    mutableStateOf(
      initialProfile.preferredLocalities.ifEmpty {
        listOf(RoomieCatalog.localitiesByCity[initialProfile.city]?.firstOrNull() ?: "Kakkanad (Infopark)")
      },
    )
  }
  var budgetRange by remember {
    mutableStateOf(
      initialProfile.budgetMin.toFloat().coerceIn(3000f, 30000f)..initialProfile.budgetMax.toFloat().coerceIn(5000f, 35000f),
    )
  }
  var moveInTimeline by rememberSaveable { mutableStateOf(initialProfile.moveInTimeline) }

  var foodPref by rememberSaveable { mutableStateOf(initialProfile.lifestyle.foodPref) }
  var nonVegHome by rememberSaveable { mutableStateOf(initialProfile.lifestyle.nonVegAtHomeAllowed) }
  var smoking by rememberSaveable { mutableStateOf(initialProfile.lifestyle.smoking) }
  var drinking by rememberSaveable { mutableStateOf(initialProfile.lifestyle.drinking) }
  var sleepSchedule by rememberSaveable { mutableStateOf(initialProfile.lifestyle.sleepSchedule) }
  var cleanliness by rememberSaveable { mutableFloatStateOf(initialProfile.lifestyle.cleanlinessLevel.toFloat()) }
  var workRoutine by rememberSaveable { mutableStateOf(initialProfile.lifestyle.workRoutine) }
  var socialEnergy by rememberSaveable { mutableStateOf(initialProfile.lifestyle.socialEnergy) }
  var guestPolicy by rememberSaveable { mutableStateOf(initialProfile.lifestyle.guestPolicy) }
  var petPref by rememberSaveable { mutableStateOf(initialProfile.lifestyle.petPref) }
  var genderPref by rememberSaveable { mutableStateOf(initialProfile.lifestyle.preferredRoommateGender) }
  var strictNoSmoking by rememberSaveable { mutableStateOf(initialProfile.lifestyle.dealbreakers.strictNoSmoking) }
  var strictPureVeg by rememberSaveable { mutableStateOf(initialProfile.lifestyle.dealbreakers.strictPureVegKitchen) }
  var strictNoPets by rememberSaveable { mutableStateOf(initialProfile.lifestyle.dealbreakers.strictNoPets) }

  var interests by remember {
    mutableStateOf(initialProfile.lifestyle.interests.ifEmpty { listOf("Coffee", "Movies", "Tech & Startups") })
  }
  var prompt1Answer by rememberSaveable {
    mutableStateOf(
      initialProfile.lifestyle.prompts.getOrNull(0)?.answer
        ?: "Keep shared spaces clean and split utility bills on time.",
    )
  }
  var prompt2Answer by rememberSaveable {
    mutableStateOf(
      initialProfile.lifestyle.prompts.getOrNull(1)?.answer
        ?: "Good coffee, chill playlist, and zero weekday chaos.",
    )
  }
  var bio by rememberSaveable { mutableStateOf(initialProfile.bio) }
  var upiId by rememberSaveable { mutableStateOf(initialProfile.upiId) }
  var validationError by rememberSaveable { mutableStateOf<String?>(null) }

  val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) photoUri = uri.toString()
  }

  val totalSteps = 5
  val stepTitles = listOf(
    "About You",
    "What Brings You Here?",
    "City, Areas & Budget",
    "Lifestyle & Dealbreakers",
    "Interests & Living Prompts",
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    // Editorial Header with Segmented 5-Pill Progress Track
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 18.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        if (step > 1 || isEditingExisting) {
          RoomieCircleIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            onClick = { if (step > 1) step -= 1 else onFinished() },
          )
        } else {
          Spacer(modifier = Modifier.size(44.dp))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = stepTitles[step - 1],
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = if (isEditingExisting) "Edit Profile · Step $step of $totalSteps" else "Step $step of $totalSteps",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          shape = CircleShape,
        ) {
          Text(
            text = "${(step * 100) / totalSteps}%",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
          )
        }
      }

      // 5-Segment Pill Progress Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        for (i in 1..totalSteps) {
          val active = i <= step
          val barColor by animateColorAsState(
            targetValue = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
            animationSpec = RoomieMotion.spatialFastSpec(),
            label = "stepBarColor",
          )
          Box(
            modifier = Modifier
              .weight(1f)
              .height(6.dp)
              .clip(CircleShape)
              .background(barColor),
          )
        }
      }
    }

    // Animated Step Viewport
    AnimatedContent(
      targetState = step,
      transitionSpec = {
        val dir = if (targetState > initialState) 1 else -1
        (slideInHorizontally { it / 4 * dir } + fadeIn()) togetherWith
          (slideOutHorizontally { -it / 4 * dir } + fadeOut())
      },
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .imePadding(),
      label = "onboardingStepContent",
    ) { currentStep ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        if (validationError != null) {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = validationError!!,
              color = MaterialTheme.colorScheme.onErrorContainer,
              style = MaterialTheme.typography.bodySmall,
              modifier = Modifier.padding(12.dp),
            )
          }
        }

        when (currentStep) {
          1 -> {
            DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
              ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                  Box(
                    modifier = Modifier
                      .size(86.dp)
                      .clip(CircleShape)
                      .border(2.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                      .padding(3.dp),
                  ) {
                    RoomiePhoto(
                      uri = photoUri,
                      label = fullName.ifBlank { "R" },
                      modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    )
                  }
                  Surface(
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                      .size(32.dp)
                      .clip(CircleShape)
                      .roomieBouncyClick(role = Role.Button) {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                      },
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(Icons.Rounded.AddAPhoto, contentDescription = "Pick profile photo", modifier = Modifier.size(16.dp))
                    }
                  }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text("Your Profile Portrait", style = MaterialTheme.typography.titleMedium)
                  Text(
                    "Real daylight photos get 3x more flatmate responses. Tap the camera icon to upload from gallery.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }

            DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                  value = fullName,
                  onValueChange = { fullName = it },
                  label = { Text("Full Name") },
                  singleLine = true,
                  shape = RoundedCornerShape(15.dp),
                  modifier = Modifier.fillMaxWidth(),
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text("Age (18+ required)", style = MaterialTheme.typography.titleSmall)
                    Surface(
                      color = MaterialTheme.colorScheme.primaryContainer,
                      contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                      shape = CircleShape,
                    ) {
                      Text(
                        text = "$age yrs",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                      )
                    }
                  }
                  Slider(
                    value = age.toFloat(),
                    onValueChange = { age = it.roundToInt() },
                    valueRange = 18f..50f,
                  )
                }

                OnboardingPillGroup("Gender", Gender.entries.map { it to it.label }, gender) { gender = it }

                OnboardingPillGroup("Occupation", OccupationType.entries.map { it to it.label }, occupationType) {
                  occupationType = it
                }

                OutlinedTextField(
                  value = orgName,
                  onValueChange = { orgName = it },
                  label = { Text(if (occupationType == OccupationType.STUDENT) "College / University" else "Company / Workplace") },
                  placeholder = { Text(if (occupationType == OccupationType.STUDENT) "e.g., CUSAT / IIT Madras" else "e.g., Infopark / TCS / Swiggy") },
                  singleLine = true,
                  shape = RoundedCornerShape(15.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }

          2 -> {
            Text(
              text = "Choose how you want to match right now. Roomie adapts your Discover deck and Explore Flats feed automatically.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            IntentBezelCard(
              intent = RenterIntent.LOOKING_FOR_ROOM,
              icon = Icons.Rounded.Search,
              accent = extended.coralAccent,
              selected = intent == RenterIntent.LOOKING_FOR_ROOM,
              onClick = { intent = RenterIntent.LOOKING_FOR_ROOM },
            )
            IntentBezelCard(
              intent = RenterIntent.HAVE_A_ROOM,
              icon = Icons.Rounded.Apartment,
              accent = extended.emeraldAccent,
              selected = intent == RenterIntent.HAVE_A_ROOM,
              onClick = { intent = RenterIntent.HAVE_A_ROOM },
            )
            IntentBezelCard(
              intent = RenterIntent.TEAM_UP,
              icon = Icons.Rounded.Groups,
              accent = MaterialTheme.colorScheme.tertiary,
              selected = intent == RenterIntent.TEAM_UP,
              onClick = { intent = RenterIntent.TEAM_UP },
            )
          }

          3 -> {
            DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OnboardingPillGroup(
                  title = "Primary City",
                  options = RoomieCatalog.cities.map { it to it },
                  selected = city,
                  onSelect = { newCity ->
                    city = newCity
                    selectedLocalities = listOf(RoomieCatalog.localitiesByCity[newCity]?.firstOrNull() ?: newCity)
                  },
                )

                val localities = RoomieCatalog.localitiesByCity[city].orEmpty()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text("Preferred Localities (up to 3)", style = MaterialTheme.typography.titleSmall)
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    localities.forEach { area ->
                      val active = area in selectedLocalities
                      TactileSelectPill(
                        label = area,
                        selected = active,
                        onClick = {
                          selectedLocalities = if (active) {
                            (selectedLocalities - area).ifEmpty { listOf(area) }
                          } else {
                            (selectedLocalities + area).takeLast(3)
                          }
                        },
                      )
                    }
                  }
                }
              }
            }

            DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val minB = (budgetRange.start / 500f).roundToInt() * 500
                val maxB = (budgetRange.endInclusive / 500f).roundToInt() * 500
                Text("Monthly Rent Budget", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                  text = "₹$minB – ₹$maxB /mo",
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                RangeSlider(
                  value = budgetRange,
                  onValueChange = { budgetRange = it },
                  valueRange = 3000f..35000f,
                )
                OnboardingPillGroup(
                  title = "Move-in Timeline",
                  options = listOf("Immediate", "Within 30 days", "1–3 months", "Flexible").map { it to it },
                  selected = moveInTimeline,
                  onSelect = { moveInTimeline = it },
                )
              }
            }
          }

          4 -> {
            DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OnboardingPillGroup("Food Habit", FoodPreference.entries.map { it to it.label }, foodPref) { foodPref = it }
                ToggleRow(
                  title = "Non-Veg Cooked at Home Allowed",
                  subtitle = "Eliminates kitchen friction upfront",
                  checked = nonVegHome,
                  onCheckedChange = { nonVegHome = it },
                )
                OnboardingPillGroup("Smoking", SmokingHabit.entries.map { it to it.label }, smoking) { smoking = it }
                OnboardingPillGroup("Drinking", DrinkingHabit.entries.map { it to it.label }, drinking) { drinking = it }
                OnboardingPillGroup("Sleep Schedule", SleepSchedule.entries.map { it to it.label }, sleepSchedule) { sleepSchedule = it }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Cleanliness Standard", style = MaterialTheme.typography.titleSmall)
                    Text(
                      "${cleanliness.roundToInt()} / 5",
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                  Slider(value = cleanliness, onValueChange = { cleanliness = it }, valueRange = 1f..5f, steps = 3)
                }
                OnboardingPillGroup("Daily Routine", WorkRoutine.entries.map { it to it.label }, workRoutine) { workRoutine = it }
                OnboardingPillGroup("Social Style", SocialEnergy.entries.map { it to it.label }, socialEnergy) { socialEnergy = it }
                OnboardingPillGroup("Guest Policy", GuestPolicy.entries.map { it to it.label }, guestPolicy) { guestPolicy = it }
                OnboardingPillGroup("Pets", PetPreference.entries.map { it to it.label }, petPref) { petPref = it }
                OnboardingPillGroup(
                  "Preferred Flatmate Gender",
                  GenderPreference.entries.map { it to it.label },
                  genderPref,
                ) { genderPref = it }
              }
            }

            DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(Icons.Rounded.Shield, contentDescription = null, tint = extended.emeraldAccent, modifier = Modifier.size(18.dp))
                  Text("Strict Dealbreakers", style = MaterialTheme.typography.titleMedium)
                }
                ToggleRow("Strict Non-Smoker Only", "Hide indoor smokers from Discover", strictNoSmoking) { strictNoSmoking = it }
                ToggleRow("Strict Pure Veg Kitchen", "Only match veg-kitchen compatible peers", strictPureVeg) { strictPureVeg = it }
                ToggleRow("Strict No Pets", "Hide users bringing pets", strictNoPets) { strictNoPets = it }
              }
            }
          }

          5 -> {
            DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Interests & Hobbies (pick up to 6)", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  RoomieCatalog.interestOptions.forEach { tag ->
                    val active = tag in interests
                    TactileSelectPill(
                      label = tag,
                      selected = active,
                      onClick = {
                        interests = if (active) interests - tag else (interests + tag).take(6)
                      },
                    )
                  }
                }
              }
            }

            DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Hinge-Style Living Prompts", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                  value = prompt1Answer,
                  onValueChange = { prompt1Answer = it },
                  label = { Text(RoomieCatalog.promptQuestions[0]) },
                  shape = RoundedCornerShape(15.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                  value = prompt2Answer,
                  onValueChange = { prompt2Answer = it },
                  label = { Text(RoomieCatalog.promptQuestions[1]) },
                  shape = RoundedCornerShape(15.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                  value = bio,
                  onValueChange = { bio = it },
                  label = { Text("Short Bio") },
                  placeholder = { Text("Tell future flatmates about your routine & vibe...") },
                  minLines = 3,
                  shape = RoundedCornerShape(15.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                  value = upiId,
                  onValueChange = { upiId = it },
                  label = { Text("UPI ID (Optional, for Flat OS Splits)") },
                  placeholder = { Text("yourname@okaxis") },
                  singleLine = true,
                  shape = RoundedCornerShape(15.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }

    // Elevated Bottom Navigation Bar
    Surface(
      color = extended.cardCore,
      border = BorderStroke(0.75.dp, extended.hairlineBorder),
      shadowElevation = 6.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (step > 1) {
          OutlinedButton(
            onClick = { step -= 1 },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .weight(0.38f)
              .height(52.dp),
          ) {
            Text("Back", style = MaterialTheme.typography.labelLarge)
          }
        }
        RoomiePrimaryButton(
          text = if (step < totalSteps) "Next Step" else if (isEditingExisting) "Save Changes" else "Finish Setup",
          onClick = {
            if (step == 1 && fullName.isBlank()) {
              validationError = "Please enter your name."
              return@RoomiePrimaryButton
            }
            if (step == 1 && age < 18) {
              validationError = "You must be at least 18 years old to use Roomie."
              return@RoomiePrimaryButton
            }
            validationError = null
            if (step < totalSteps) {
              step += 1
            } else {
              val updated = initialProfile.copy(
                fullName = fullName.trim(),
                age = age,
                gender = gender,
                occupationType = occupationType,
                organizationName = orgName.trim().ifBlank { "Independent" },
                intent = intent,
                city = city,
                preferredLocalities = selectedLocalities.ifEmpty {
                  listOf(RoomieCatalog.localitiesByCity[city]?.firstOrNull() ?: city)
                },
                budgetMin = (budgetRange.start / 500f).roundToInt() * 500,
                budgetMax = (budgetRange.endInclusive / 500f).roundToInt() * 500,
                moveInTimeline = moveInTimeline,
                bio = bio.trim().ifBlank { "Looking for a friendly, respectful flatmate in $city." },
                photoUrls = listOf(photoUri),
                upiId = upiId.trim(),
                onboardingCompleted = true,
                lifestyle = initialProfile.lifestyle.copy(
                  foodPref = foodPref,
                  nonVegAtHomeAllowed = nonVegHome,
                  smoking = smoking,
                  drinking = drinking,
                  sleepSchedule = sleepSchedule,
                  cleanlinessLevel = cleanliness.roundToInt().coerceIn(1, 5),
                  workRoutine = workRoutine,
                  socialEnergy = socialEnergy,
                  guestPolicy = guestPolicy,
                  petPref = petPref,
                  preferredRoommateGender = genderPref,
                  interests = interests,
                  prompts = listOf(
                    PromptAnswer(RoomieCatalog.promptQuestions[0], prompt1Answer.trim()),
                    PromptAnswer(RoomieCatalog.promptQuestions[1], prompt2Answer.trim()),
                  ),
                  dealbreakers = Dealbreakers(
                    strictNoSmoking = strictNoSmoking,
                    strictPureVegKitchen = strictPureVeg,
                    strictNoPets = strictNoPets,
                    strictBudgetOverlap = true,
                  ),
                ),
              )
              scope.launch {
                repository.saveProfile(updated)
                onFinished()
              }
            }
          },
          modifier = Modifier.weight(if (step > 1) 0.62f else 1f),
        )
      }
    }
  }
}

@Composable
private fun IntentBezelCard(
  intent: RenterIntent,
  icon: ImageVector,
  accent: Color,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val extended = RoomieTheme.extendedColors
  val outerBg by animateColorAsState(
    targetValue = if (selected) accent.copy(alpha = 0.22f) else extended.bezelOuter,
    animationSpec = RoomieMotion.spatialFastSpec(),
    label = "intentOuter",
  )

  DoubleBezelCard(
    outerColor = outerBg,
    innerColor = if (selected) extended.cardCore else extended.cardCore,
    outerRadius = 24.dp,
    bezelPadding = 4.dp,
    innerPadding = PaddingValues(18.dp),
    onClick = onClick,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = if (selected) accent else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.size(52.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = intent.label,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = intent.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Box(
        modifier = Modifier
          .size(26.dp)
          .clip(CircleShape)
          .background(if (selected) accent else Color.Transparent)
          .border(1.5.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        if (selected) {
          Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(16.dp))
        }
      }
    }
  }
}

@Composable
private fun TactileSelectPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val bg by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
    animationSpec = RoomieMotion.spatialFastSpec(),
    label = "pillBg",
  )
  val fg by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
    animationSpec = RoomieMotion.spatialFastSpec(),
    label = "pillFg",
  )

  Surface(
    color = bg,
    contentColor = fg,
    shape = CircleShape,
    border = if (selected) null else BorderStroke(0.75.dp, RoomieTheme.extendedColors.hairlineBorder),
    modifier = Modifier
      .clip(CircleShape)
      .roomieBouncyClick(role = Role.Checkbox, onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      if (selected) {
        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> OnboardingPillGroup(
  title: String,
  options: List<Pair<T, String>>,
  selected: T,
  onSelect: (T) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      options.forEach { (value, label) ->
        TactileSelectPill(
          label = label,
          selected = value == selected,
          onClick = { onSelect(value) },
        )
      }
    }
  }
}

@Composable
private fun ToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}

package com.roomie.app.feature.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomiePrimaryButton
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
  initialProfile: UserProfile,
  isEditingExisting: Boolean = false,
  onFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()

  var step by rememberSaveable { mutableIntStateOf(1) }
  var fullName by rememberSaveable { mutableStateOf(initialProfile.fullName) }
  var age by rememberSaveable { mutableIntStateOf(initialProfile.age.coerceAtLeast(18)) }
  var gender by rememberSaveable { mutableStateOf(initialProfile.gender) }
  var occupationType by rememberSaveable { mutableStateOf(initialProfile.occupationType) }
  var orgName by rememberSaveable { mutableStateOf(initialProfile.organizationName) }
  var photoUri by rememberSaveable { mutableStateOf(initialProfile.photoUrls.firstOrNull() ?: "roomie://avatar/${initialProfile.email}") }

  var intent by rememberSaveable { mutableStateOf(initialProfile.intent) }
  var city by rememberSaveable { mutableStateOf(initialProfile.city) }
  var selectedLocalities by remember { mutableStateOf(initialProfile.preferredLocalities.ifEmpty { listOf(RoomieCatalog.localitiesByCity[initialProfile.city]?.firstOrNull() ?: "Kakkanad (Infopark)") }) }
  var budgetRange by remember { mutableStateOf(initialProfile.budgetMin.toFloat().coerceIn(3000f, 30000f)..initialProfile.budgetMax.toFloat().coerceIn(5000f, 35000f)) }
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

  var interests by remember { mutableStateOf(initialProfile.lifestyle.interests.ifEmpty { listOf("Coffee", "Movies", "Tech & Startups") }) }
  var prompt1Answer by rememberSaveable {
    mutableStateOf(initialProfile.lifestyle.prompts.getOrNull(0)?.answer ?: "Keep shared spaces clean and split utility bills on time.")
  }
  var prompt2Answer by rememberSaveable {
    mutableStateOf(initialProfile.lifestyle.prompts.getOrNull(1)?.answer ?: "Good coffee, chill playlist, and zero weekday chaos.")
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

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = if (isEditingExisting) "Edit Profile · Step $step/$totalSteps" else "Setup Profile · Step $step/$totalSteps",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = stepTitles[step - 1],
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        navigationIcon = {
          if (step > 1 || isEditingExisting) {
            IconButton(
              onClick = {
                if (step > 1) step -= 1 else onFinished()
              },
            ) {
              Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
          }
        },
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 2.dp,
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
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(0.4f)
                .height(50.dp),
            ) {
              Text("Back")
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
            modifier = Modifier.weight(if (step > 1) 0.6f else 1f),
          )
        }
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .consumeWindowInsets(innerPadding)
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      LinearProgressIndicator(
        progress = { step.toFloat() / totalSteps.toFloat() },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(CircleShape),
      )

      if (validationError != null) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = RoundedCornerShape(12.dp),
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

      when (step) {
        1 -> {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            Box(contentAlignment = Alignment.BottomEnd) {
              RoomiePhoto(
                uri = photoUri,
                label = fullName.ifBlank { "R" },
                modifier = Modifier
                  .size(84.dp)
                  .clip(CircleShape),
              )
              Surface(
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier
                  .size(30.dp)
                  .clickable {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                  },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Rounded.AddAPhoto, contentDescription = "Pick profile photo", modifier = Modifier.size(16.dp))
                }
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text("Profile Photo", style = MaterialTheme.typography.titleSmall)
              Text(
                "Tap the camera icon to choose from gallery, or keep your clean monogram card.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text("Age (18+ required)", style = MaterialTheme.typography.titleSmall)
              Text("$age years", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Slider(
              value = age.toFloat(),
              onValueChange = { age = it.roundToInt() },
              valueRange = 18f..50f,
            )
          }

          ChipGroupSection("Gender", Gender.entries.map { it to it.label }, gender) { gender = it }

          ChipGroupSection("Occupation", OccupationType.entries.map { it to it.label }, occupationType) {
            occupationType = it
          }

          OutlinedTextField(
            value = orgName,
            onValueChange = { orgName = it },
            label = { Text(if (occupationType == OccupationType.STUDENT) "College / University" else "Company / Workplace") },
            placeholder = { Text(if (occupationType == OccupationType.STUDENT) "e.g., CUSAT / IIT Madras" else "e.g., Infopark / TCS / Swiggy") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )
        }

        2 -> {
          Text(
            text = "Choose how you want to match right now. You can switch anytime.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          IntentOptionCard(
            intent = RenterIntent.LOOKING_FOR_ROOM,
            icon = Icons.Rounded.Search,
            selected = intent == RenterIntent.LOOKING_FOR_ROOM,
            onClick = { intent = RenterIntent.LOOKING_FOR_ROOM },
          )
          IntentOptionCard(
            intent = RenterIntent.HAVE_A_ROOM,
            icon = Icons.Rounded.Apartment,
            selected = intent == RenterIntent.HAVE_A_ROOM,
            onClick = { intent = RenterIntent.HAVE_A_ROOM },
          )
          IntentOptionCard(
            intent = RenterIntent.TEAM_UP,
            icon = Icons.Rounded.Groups,
            selected = intent == RenterIntent.TEAM_UP,
            onClick = { intent = RenterIntent.TEAM_UP },
          )
        }

        3 -> {
          ChipGroupSection(
            title = "City",
            options = RoomieCatalog.cities.map { it to it },
            selected = city,
            onSelect = { newCity ->
              city = newCity
              selectedLocalities = listOf(RoomieCatalog.localitiesByCity[newCity]?.firstOrNull() ?: newCity)
            },
          )

          val localities = RoomieCatalog.localitiesByCity[city].orEmpty()
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Preferred Localities (select up to 3)", style = MaterialTheme.typography.titleSmall)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              localities.forEach { area ->
                val active = area in selectedLocalities
                FilterChip(
                  selected = active,
                  onClick = {
                    selectedLocalities = if (active) {
                      (selectedLocalities - area).ifEmpty { listOf(area) }
                    } else {
                      (selectedLocalities + area).takeLast(3)
                    }
                  },
                  label = { Text(area) },
                  leadingIcon = if (active) {
                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                  } else null,
                )
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val minB = (budgetRange.start / 500f).roundToInt() * 500
            val maxB = (budgetRange.endInclusive / 500f).roundToInt() * 500
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Monthly Rent Budget", style = MaterialTheme.typography.titleSmall)
              Text("₹$minB – ₹$maxB", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            RangeSlider(
              value = budgetRange,
              onValueChange = { budgetRange = it },
              valueRange = 3000f..35000f,
            )
          }

          ChipGroupSection(
            title = "Move-in Timeline",
            options = listOf("Immediate", "Within 30 days", "1–3 months", "Flexible").map { it to it },
            selected = moveInTimeline,
            onSelect = { moveInTimeline = it },
          )
        }

        4 -> {
          ChipGroupSection("Food Habit", FoodPreference.entries.map { it to it.label }, foodPref) { foodPref = it }
          ToggleRow(
            title = "Non-Veg Cooked at Home Allowed",
            subtitle = "Helps avoid kitchen friction upfront",
            checked = nonVegHome,
            onCheckedChange = { nonVegHome = it },
          )
          ChipGroupSection("Smoking", SmokingHabit.entries.map { it to it.label }, smoking) { smoking = it }
          ChipGroupSection("Drinking", DrinkingHabit.entries.map { it to it.label }, drinking) { drinking = it }
          ChipGroupSection("Sleep Schedule", SleepSchedule.entries.map { it to it.label }, sleepSchedule) { sleepSchedule = it }
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Cleanliness Expectation", style = MaterialTheme.typography.titleSmall)
              Text(
                "${cleanliness.roundToInt()} / 5",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Slider(value = cleanliness, onValueChange = { cleanliness = it }, valueRange = 1f..5f, steps = 3)
          }
          ChipGroupSection("Daily Routine", WorkRoutine.entries.map { it to it.label }, workRoutine) { workRoutine = it }
          ChipGroupSection("Social Style", SocialEnergy.entries.map { it to it.label }, socialEnergy) { socialEnergy = it }
          ChipGroupSection("Guest Policy", GuestPolicy.entries.map { it to it.label }, guestPolicy) { guestPolicy = it }
          ChipGroupSection("Pets", PetPreference.entries.map { it to it.label }, petPref) { petPref = it }
          ChipGroupSection(
            "Preferred Flatmate Gender",
            GenderPreference.entries.map { it to it.label },
            genderPref,
          ) { genderPref = it }

          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("Strict Dealbreakers", style = MaterialTheme.typography.titleSmall)
              ToggleRow("Strict Non-Smoker Only", "Hide indoor smokers from Discover", strictNoSmoking) { strictNoSmoking = it }
              ToggleRow("Strict Pure Veg Kitchen", "Only match veg-kitchen compatible peers", strictPureVeg) { strictPureVeg = it }
              ToggleRow("Strict No Pets", "Hide users bringing pets", strictNoPets) { strictNoPets = it }
            }
          }
        }

        5 -> {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Interests & Hobbies (pick 3+)", style = MaterialTheme.typography.titleSmall)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              RoomieCatalog.interestOptions.forEach { tag ->
                val active = tag in interests
                FilterChip(
                  selected = active,
                  onClick = {
                    interests = if (active) interests - tag else (interests + tag).take(6)
                  },
                  label = { Text(tag) },
                )
              }
            }
          }

          OutlinedTextField(
            value = prompt1Answer,
            onValueChange = { prompt1Answer = it },
            label = { Text(RoomieCatalog.promptQuestions[0]) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )

          OutlinedTextField(
            value = prompt2Answer,
            onValueChange = { prompt2Answer = it },
            label = { Text(RoomieCatalog.promptQuestions[1]) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )

          OutlinedTextField(
            value = bio,
            onValueChange = { bio = it },
            label = { Text("Short Bio") },
            placeholder = { Text("Tell future flatmates about your routine & vibe...") },
            minLines = 3,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )

          OutlinedTextField(
            value = upiId,
            onValueChange = { upiId = it },
            label = { Text("UPI ID (Optional, for Flat OS Expense Splits)") },
            placeholder = { Text("yourname@okaxis") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun IntentOptionCard(
  intent: RenterIntent,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(
      width = if (selected) 2.dp else 1.dp,
      color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(icon, contentDescription = null)
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = intent.label,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = intent.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (selected) {
        Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChipGroupSection(
  title: String,
  options: List<Pair<T, String>>,
  selected: T,
  onSelect: (T) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(title, style = MaterialTheme.typography.titleSmall)
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      options.forEach { (value, label) ->
        val isSelected = value == selected
        FilterChip(
          selected = isSelected,
          onClick = { onSelect(value) },
          label = { Text(label) },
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
      Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}

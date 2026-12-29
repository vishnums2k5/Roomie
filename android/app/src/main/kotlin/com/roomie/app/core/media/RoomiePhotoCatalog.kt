package com.roomie.app.core.media

import android.content.Context
import androidx.annotation.DrawableRes
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.size.Precision
import com.roomie.app.R
import com.roomie.app.domain.model.Gender
import com.roomie.app.domain.model.RoomListing
import com.roomie.app.domain.model.UserProfile
import kotlin.math.abs

/**
 * Resolves Roomie's bundled zero-latency offline WebP photography assets
 * (avatars, room interiors, hero backdrop) and pre-warms Coil's memory cache on startup.
 */
object RoomiePhotoCatalog {

  val heroLivingRes: Int = R.drawable.hero_living

  private val femaleAvatars = intArrayOf(
    R.drawable.avatar_f1,
    R.drawable.avatar_f2,
    R.drawable.avatar_f3,
    R.drawable.avatar_f4,
    R.drawable.avatar_f5,
    R.drawable.avatar_f6,
  )

  private val maleAvatars = intArrayOf(
    R.drawable.avatar_m1,
    R.drawable.avatar_m2,
    R.drawable.avatar_m3,
    R.drawable.avatar_m4,
    R.drawable.avatar_m5,
    R.drawable.avatar_m6,
  )

  private val roomPhotos = intArrayOf(
    R.drawable.room_1,
    R.drawable.room_2,
    R.drawable.room_3,
    R.drawable.room_4,
    R.drawable.room_5,
    R.drawable.room_6,
    R.drawable.room_7,
    R.drawable.room_8,
  )

  private val namedDrawableMap: Map<String, Int> = mapOf(
    // Direct resource names
    "hero_living" to R.drawable.hero_living,
    "avatar_f1" to R.drawable.avatar_f1,
    "avatar_f2" to R.drawable.avatar_f2,
    "avatar_f3" to R.drawable.avatar_f3,
    "avatar_f4" to R.drawable.avatar_f4,
    "avatar_f5" to R.drawable.avatar_f5,
    "avatar_f6" to R.drawable.avatar_f6,
    "avatar_m1" to R.drawable.avatar_m1,
    "avatar_m2" to R.drawable.avatar_m2,
    "avatar_m3" to R.drawable.avatar_m3,
    "avatar_m4" to R.drawable.avatar_m4,
    "avatar_m5" to R.drawable.avatar_m5,
    "avatar_m6" to R.drawable.avatar_m6,
    "room_1" to R.drawable.room_1,
    "room_2" to R.drawable.room_2,
    "room_3" to R.drawable.room_3,
    "room_4" to R.drawable.room_4,
    "room_5" to R.drawable.room_5,
    "room_6" to R.drawable.room_6,
    "room_7" to R.drawable.room_7,
    "room_8" to R.drawable.room_8,
    // Seeded Kochi female & male profiles (zero duplicates within Kochi!)
    "ananya" to R.drawable.avatar_f1,
    "meera" to R.drawable.avatar_f2,
    "sneha" to R.drawable.avatar_f3,
    "diya" to R.drawable.avatar_f4,
    "fathima" to R.drawable.avatar_f6,
    "arjun" to R.drawable.avatar_m1,
    "rohan" to R.drawable.avatar_m2,
    "karthik" to R.drawable.avatar_m3,
    // Seeded Bengaluru profiles
    "priya" to R.drawable.avatar_f5,
    "kavya" to R.drawable.avatar_f6,
    "ritika" to R.drawable.avatar_f4,
    "tanvi" to R.drawable.avatar_f1,
    "aditya" to R.drawable.avatar_m4,
    "nikhil" to R.drawable.avatar_m5,
    "siddharth" to R.drawable.avatar_m2,
    "vikram" to R.drawable.avatar_m3,
    // Seeded Chennai profiles
    "divya" to R.drawable.avatar_f2,
    "harini" to R.drawable.avatar_f3,
    "aishwarya" to R.drawable.avatar_f4,
    "pranav" to R.drawable.avatar_m6,
    "vignesh" to R.drawable.avatar_m1,
    // Seeded Hyderabad profiles
    "shreya" to R.drawable.avatar_f5,
    "neha" to R.drawable.avatar_f1,
    "rahul" to R.drawable.avatar_m5,
    "varun" to R.drawable.avatar_m4,
    // Seeded rooms
    "kochi_arjun_1" to R.drawable.room_1,
    "kochi_arjun_2" to R.drawable.room_6,
    "kochi_sneha_1" to R.drawable.room_2,
    "kochi_sneha_2" to R.drawable.room_3,
    "kochi_meera_1" to R.drawable.room_5,
    "kochi_fathima_1" to R.drawable.room_8,
    "blr_priya_1" to R.drawable.room_5,
    "blr_aditya_1" to R.drawable.room_2,
    "blr_nikhil_1" to R.drawable.room_7,
    "blr_vikram_1" to R.drawable.room_8,
    "chn_divya_1" to R.drawable.room_1,
    "chn_pranav_1" to R.drawable.room_2,
    "hyd_rahul_1" to R.drawable.room_7,
    "hyd_shreya_1" to R.drawable.room_5,
  )

  fun isExternalUri(uri: String?): Boolean {
    if (uri.isNullOrBlank()) return false
    return uri.startsWith("content://") ||
      uri.startsWith("file://") ||
      uri.startsWith("http://") ||
      uri.startsWith("https://") ||
      uri.startsWith("/")
  }

  /**
   * Resolves a Roomie internal URI (or fallback label) to a bundled WebP drawable resource.
   * Returns null only when [uri] is an external URI handled directly by Coil.
   */
  @DrawableRes
  fun resolveBundledDrawable(uri: String?, label: String, isRoom: Boolean): Int? {
    if (isExternalUri(uri)) return null

    if (!uri.isNullOrBlank()) {
      val token = uri
        .removePrefix("roomie://res/")
        .removePrefix("roomie://avatar/")
        .removePrefix("roomie://room/")
        .lowercase()
      namedDrawableMap[token]?.let { return it }
    }

    val key = (uri ?: label).lowercase()
    val pool = if (isRoom) roomPhotos else {
      val likelyMale = key.contains("_m") || key.contains("arjun") || key.contains("rohan") ||
        key.contains("karthik") || key.contains("aditya") || key.contains("nikhil") ||
        key.contains("rahul") || key.contains("varun") || key.contains("pranav")
      if (likelyMale) maleAvatars else femaleAvatars
    }
    return pool[abs(key.hashCode()) % pool.size]
  }

  /**
   * Returns a rich 3-slide visual story deck for Discover cards (Portrait + Room/Vibe + Balcony/Living).
   */
  fun storyPhotosForProfile(user: UserProfile): List<String> {
    val primary = user.photoUrls.firstOrNull() ?: if (user.gender == Gender.MALE) {
      "roomie://res/avatar_m${(abs(user.id.hashCode()) % maleAvatars.size) + 1}"
    } else {
      "roomie://res/avatar_f${(abs(user.id.hashCode()) % femaleAvatars.size) + 1}"
    }
    val hash = abs(user.id.hashCode())
    val roomA = "roomie://res/room_${(hash % 4) + 1}"
    val roomB = "roomie://res/room_${((hash + 3) % 4) + 5}"
    val extras = user.photoUrls.drop(1)
    return (listOf(primary) + extras + listOf(roomA, roomB)).distinct().take(3)
  }

  /**
   * Returns a 3-photo Airbnb-style gallery for Explore Flats room carousels (Bedroom + Living/Balcony + Kitchen).
   */
  fun galleryForRoom(room: RoomListing): List<String> {
    val existing = room.photoUrls.filter { it.isNotBlank() }
    val hash = abs(room.id.hashCode())
    val supplements = listOf(
      "roomie://res/room_${(hash % 8) + 1}",
      "roomie://res/room_${((hash + 2) % 8) + 1}",
      "roomie://res/room_${((hash + 5) % 8) + 1}",
    )
    return (existing + supplements).distinct().take(3)
  }

  /**
   * Pre-warms hero + initial Kochi portraits & rooms into Coil's memory cache off the main thread
   * so first frame rendering is instantaneous with zero decode hitch.
   */
  fun prewarmInitialAssets(context: Context) {
    val loader = SingletonImageLoader.get(context)
    val initialDrawables = intArrayOf(
      R.drawable.hero_living,
      R.drawable.avatar_f1,
      R.drawable.avatar_f2,
      R.drawable.avatar_f3,
      R.drawable.avatar_f4,
      R.drawable.avatar_m1,
      R.drawable.avatar_m2,
      R.drawable.room_1,
      R.drawable.room_2,
      R.drawable.room_3,
    )
    for (resId in initialDrawables) {
      val req = ImageRequest.Builder(context)
        .data(resId)
        .size(640, 840)
        .precision(Precision.INEXACT)
        .build()
      loader.enqueue(req)
    }
  }
}

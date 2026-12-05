package com.example.domain.engine

import com.example.domain.model.ExerciseGuide
import com.example.domain.model.ExercisePoseType
import com.example.domain.model.FitnessLevel
import com.example.domain.model.MuscleTarget
import com.example.domain.model.RecommendedExercise
import com.example.domain.model.UserProfile
import com.example.domain.model.WarmupCooldownStep
import com.example.domain.model.WorkoutLocation

object WorkoutRecommendationEngine {

  val allExercises: List<ExerciseGuide> =
    listOf(
      // --- LATIHAN RUMAH ---
      ExerciseGuide(
        id = "push_up",
        name = "Push-Up",
        muscleTargets =
          listOf(MuscleTarget.DADA, MuscleTarget.LENGAN, MuscleTarget.BAHU, MuscleTarget.SELURUH_TUBUH),
        supportedLocations = setOf(WorkoutLocation.RUMAH, WorkoutLocation.GYM),
        poseType = ExercisePoseType.PUSH_UP,
        shortDescription = "Melatih otot dada, bahu depan, dan lengan belakang (tricep).",
        steps =
          listOf(
            "Letakkan telapak tangan sedikit lebih lebar dari bahu di lantai.",
            "Jaga tubuh lurus dari kepala hingga tumit, kencangkan perut.",
            "Turunkan dada perlahan hingga siku membentuk sudut ~45 derajat.",
            "Dorong kembali ke posisi awal secara terkontrol.",
          ),
        breathingTip = "Tarik napas saat turun, buang napas saat mendorong ke atas.",
        safetyNote = "Jika terasa berat, tumpukan lutut di lantai (knee push-up).",
      ),
      ExerciseGuide(
        id = "squat",
        name = "Squat",
        muscleTargets = listOf(MuscleTarget.KAKI, MuscleTarget.SELURUH_TUBUH),
        supportedLocations = setOf(WorkoutLocation.RUMAH, WorkoutLocation.GYM),
        poseType = ExercisePoseType.SQUAT,
        shortDescription = "Gerakan dasar penguat otot paha, pinggul, dan bokong.",
        steps =
          listOf(
            "Berdiri dengan kaki selebar bahu, jari kaki sedikit mengarah keluar.",
            "Dorong pinggul ke belakang seperti hendak duduk di kursi.",
            "Turun hingga paha sejajar lantai, jaga lutut sejajar arah jari kaki.",
            "Tekan tumit ke lantai untuk berdiri tegak kembali.",
          ),
        breathingTip = "Tarik napas saat turun, buang napas saat berdiri.",
        safetyNote = "Pastikan punggung tetap lurus dan tumit tidak terangkat.",
      ),
      ExerciseGuide(
        id = "plank",
        name = "Plank",
        muscleTargets = listOf(MuscleTarget.PERUT, MuscleTarget.SELURUH_TUBUH),
        supportedLocations = setOf(WorkoutLocation.RUMAH, WorkoutLocation.GYM),
        isIsometricSeconds = true,
        poseType = ExercisePoseType.PLANK,
        shortDescription = "Menahan posisi tubuh lurus untuk melatih kekuatan inti perut dan punggung.",
        steps =
          listOf(
            "Topang tubuh dengan kedua lengan bawah (siku tepat di bawah bahu).",
            "Luruskan kaki ke belakang dengan bertumpu pada ujung jari kaki.",
            "Kencangkan otot perut dan bokong agar pinggul tidak turun atau terlalu naik.",
            "Tahan posisi sesuai durasi sambil bernapas teratur.",
          ),
        breathingTip = "Bernapas pelan dan teratur, jangan menahan napas.",
        safetyNote = "Hentikan segera jika punggung bawah terasa nyeri.",
      ),
      ExerciseGuide(
        id = "lunges",
        name = "Lunges",
        muscleTargets = listOf(MuscleTarget.KAKI, MuscleTarget.SELURUH_TUBUH),
        supportedLocations = setOf(WorkoutLocation.RUMAH),
        poseType = ExercisePoseType.LUNGES,
        shortDescription = "Melatih keseimbangan serta kekuatan paha depan, belakang, dan bokong.",
        steps =
          listOf(
            "Berdiri tegak dengan tangan di pinggang.",
            "Langkahkan satu kaki ke depan dan tekuk kedua lutut hingga 90 derajat.",
            "Pastikan lutut depan tidak melewati ujung jari kaki.",
            "Dorong kaki depan kembali ke posisi berdiri, lalu ganti kaki.",
          ),
        breathingTip = "Tarik napas saat melangkah turun, buang napas saat kembali berdiri.",
        safetyNote = "Jaga pandangan ke depan dan tubuh tetap tegak.",
      ),
      ExerciseGuide(
        id = "sit_up",
        name = "Sit-Up",
        muscleTargets = listOf(MuscleTarget.PERUT, MuscleTarget.SELURUH_TUBUH),
        supportedLocations = setOf(WorkoutLocation.RUMAH),
        poseType = ExercisePoseType.SIT_UP,
        shortDescription = "Melatih otot perut bagian depan dengan gerakan terkontrol.",
        steps =
          listOf(
            "Berbaring telentang dengan lutut ditekuk dan telapak kaki menempel di lantai.",
            "Silangkan tangan di dada atau letakkan ringan di samping kepala.",
            "Angkat tubuh bagian atas ke arah lutut dengan mengaktifkan otot perut.",
            "Turunkan punggung kembali ke matras secara perlahan.",
          ),
        breathingTip = "Buang napas saat mengangkat tubuh, tarik napas saat turun.",
        safetyNote = "Hindari menarik leher dengan tangan saat naik.",
      ),
      ExerciseGuide(
        id = "pull_up",
        name = "Pull-Up (Jika Ada Palang)",
        muscleTargets = listOf(MuscleTarget.PUNGGUNG, MuscleTarget.LENGAN, MuscleTarget.SELURUH_TUBUH),
        supportedLocations = setOf(WorkoutLocation.RUMAH),
        requiresPullUpBar = true,
        poseType = ExercisePoseType.PULL_UP,
        shortDescription = "Latihan tarik beban tubuh untuk otot punggung atas dan bisep.",
        steps =
          listOf(
            "Genggam palang pull-up selebar bahu dengan telapak menghadap ke depan.",
            "Tarik bahu ke bawah dan angkat dada mendekati palang.",
            "Tahan sejenak di atas lalu turunkan tubuh perlahan hingga lengan lurus.",
          ),
        breathingTip = "Buang napas saat menarik badan ke atas, tarik napas saat turun.",
        safetyNote = "Pastikan palang terpasang kuat dan kokoh. Jika belum kuat, lakukan gerakan menggantung atau dibantu kursi.",
      ),
      ExerciseGuide(
        id = "pike_push_up",
        name = "Pike Push-Up",
        muscleTargets = listOf(MuscleTarget.BAHU, MuscleTarget.LENGAN),
        supportedLocations = setOf(WorkoutLocation.RUMAH),
        poseType = ExercisePoseType.PIKE_PUSH_UP,
        shortDescription = "Variasi push-up posisi V terbalik untuk menguatkan otot bahu tanpa alat.",
        steps =
          listOf(
            "Mulai dari posisi push-up lalu dorong pinggul ke atas membentuk huruf V terbalik.",
            "Tekuk siku secara perlahan dan arahkan puncak kepala mendekati lantai.",
            "Dorong lantai kembali hingga lengan lurus.",
          ),
        breathingTip = "Tarik napas saat kepala turun, buang napas saat mendorong.",
        safetyNote = "Jangan mengunci siku terlalu keras di posisi atas.",
      ),
      ExerciseGuide(
        id = "tricep_dip",
        name = "Tricep Dip (Kursi Stabil)",
        muscleTargets = listOf(MuscleTarget.LENGAN),
        supportedLocations = setOf(WorkoutLocation.RUMAH),
        poseType = ExercisePoseType.TRICEP_DIP,
        shortDescription = "Melatih otot lengan bagian belakang menggunakan kursi atau bangku stabil.",
        steps =
          listOf(
            "Duduk di tepi kursi kokoh, pegang tepi kursi dengan jari mengarah ke depan.",
            "Geser pinggul maju melewati tepi kursi, lutut ditekuk 90 derajat.",
            "Tekuk siku perlahan menurunkan tubuh, lalu dorong kembali ke atas.",
          ),
        breathingTip = "Tarik napas saat turun, buang napas saat mendorong naik.",
        safetyNote = "Gunakan kursi yang tidak bergeser atau bersandar ke dinding.",
      ),
      ExerciseGuide(
        id = "superman_hold",
        name = "Superman Hold",
        muscleTargets = listOf(MuscleTarget.PUNGGUNG),
        supportedLocations = setOf(WorkoutLocation.RUMAH),
        isIsometricSeconds = true,
        poseType = ExercisePoseType.SUPERMAN_HOLD,
        shortDescription = "Menguatkan otot punggung bawah dan postur tubuh tanpa alat.",
        steps =
          listOf(
            "Berbaring tengkurap di matras dengan lengan lurus ke depan.",
            "Angkat dada, lengan, dan kaki sedikit dari lantai secara bersamaan.",
            "Tahan sejenak sambil menjaga leher tetap netral memandang ke bawah.",
          ),
        breathingTip = "Bernapas perlahan dan stabil selama menahan posisi.",
        safetyNote = "Angkat secukupnya, hindari melengkungkan punggung secara berlebihan.",
      ),

      // --- LATIHAN GYM (MESIN & DASAR) ---
      ExerciseGuide(
        id = "leg_press",
        name = "Leg Press Machine",
        muscleTargets = listOf(MuscleTarget.KAKI, MuscleTarget.SELURUH_TUBUH),
        supportedLocations = setOf(WorkoutLocation.GYM),
        poseType = ExercisePoseType.LEG_PRESS,
        shortDescription = "Mesin latihan kaki dengan lintasan terarah sehingga aman bagi pemula.",
        steps =
          listOf(
            "Duduk bersandar penuh pada bantalan mesin, kaki selebar bahu di pelat pijakan.",
            "Lepaskan pengunci beban dan tekuk lutut perlahan mendekati dada.",
            "Dorong pelat kembali tanpa mengunci lutut secara penuh.",
          ),
        breathingTip = "Tarik napas saat beban turun, buang napas saat mendorong.",
        safetyNote = "Mulai dari beban ringan dan pastikan pinggul tetap menempel di kursi.",
      ),
      ExerciseGuide(
        id = "chest_press_machine",
        name = "Chest Press Machine",
        muscleTargets = listOf(MuscleTarget.DADA, MuscleTarget.LENGAN, MuscleTarget.SELURUH_TUBUH),
        supportedLocations = setOf(WorkoutLocation.GYM),
        poseType = ExercisePoseType.CHEST_PRESS_MACHINE,
        shortDescription = "Mesin terpandu untuk melatih otot dada dan tricep dengan stabil.",
        steps =
          listOf(
            "Atur tinggi kursi agar pegangan sejajar dengan bagian tengah dada.",
            "Sandarkan punggung rapat dan dorong pegangan ke depan hingga lengan hampir lurus.",
            "Kembalikan pegangan secara perlahan dan terkontrol.",
          ),
        breathingTip = "Buang napas saat mendorong ke depan, tarik napas saat kembali.",
        safetyNote = "Pilih pin beban yang dapat dikontrol untuk seluruh repetisi.",
      ),
      ExerciseGuide(
        id = "lat_pulldown",
        name = "Lat Pulldown Machine",
        muscleTargets = listOf(MuscleTarget.PUNGGUNG, MuscleTarget.LENGAN, MuscleTarget.SELURUH_TUBUH),
        supportedLocations = setOf(WorkoutLocation.GYM),
        poseType = ExercisePoseType.LAT_PULLDOWN,
        shortDescription = "Mesin kabel untuk membentuk dan menguatkan otot punggung atas.",
        steps =
          listOf(
            "Duduk dengan paha terkunci di bawah bantalan penahan.",
            "Genggam palang sedikit lebih lebar dari bahu, dada agak tegak.",
            "Tarik palang ke arah dada atas, lalu kembalikan ke atas secara terkontrol.",
          ),
        breathingTip = "Buang napas saat menarik palang ke bawah, tarik napas saat naik.",
        safetyNote = "Hindari menarik palang ke belakang leher atau mengayun badan.",
      ),
      ExerciseGuide(
        id = "seated_row",
        name = "Seated Cable Row",
        muscleTargets = listOf(MuscleTarget.PUNGGUNG),
        supportedLocations = setOf(WorkoutLocation.GYM),
        poseType = ExercisePoseType.SEATED_ROW,
        shortDescription = "Melatih otot punggung tengah dan memperbaiki postur bahu.",
        steps =
          listOf(
            "Duduk tegak, kaki menapak di pijakan, lutut sedikit ditekuk.",
            "Tarik pegangan ke arah perut sambil merapatkan tulang belikat.",
            "Kembalikan beban perlahan tanpa membungkukkan punggung.",
          ),
        breathingTip = "Buang napas saat menarik, tarik napas saat meluruskan lengan.",
        safetyNote = "Jaga punggung tetap tegak dan tidak membungkuk.",
      ),
      ExerciseGuide(
        id = "shoulder_press_machine",
        name = "Shoulder Press Machine",
        muscleTargets = listOf(MuscleTarget.BAHU, MuscleTarget.SELURUH_TUBUH),
        supportedLocations = setOf(WorkoutLocation.GYM),
        poseType = ExercisePoseType.SHOULDER_PRESS_MACHINE,
        shortDescription = "Mesin aman untuk melatih kekuatan bahu tanpa risiko kehilangan keseimbangan.",
        steps =
          listOf(
            "Atur kursi agar pegangan sejajar bahu.",
            "Dorong pegangan lurus ke atas hingga lengan hampir lurus.",
            "Turunkan perlahan kembali sejajar bahu.",
          ),
        breathingTip = "Buang napas saat mendorong ke atas, tarik napas saat turun.",
        safetyNote = "Jaga punggung menempel pada sandaran kursi.",
      ),
      ExerciseGuide(
        id = "cable_crunch",
        name = "Cable Crunch / Ab Machine",
        muscleTargets = listOf(MuscleTarget.PERUT, MuscleTarget.SELURUH_TUBUH),
        supportedLocations = setOf(WorkoutLocation.GYM),
        poseType = ExercisePoseType.CABLE_CRUNCH,
        shortDescription = "Melatih otot perut dengan beban ringan yang mudah disesuaikan.",
        steps =
          listOf(
            "Berlutut di depan mesin kabel sambil memegang tali di samping kepala.",
            "Tekuk tubuh ke depan menggunakan otot perut, bukan pinggul.",
            "Kembali perlahan ke posisi awal secara terkontrol.",
          ),
        breathingTip = "Buang napas saat menekuk perut, tarik napas saat naik.",
        safetyNote = "Gunakan beban ringan agar fokus tetap pada otot perut.",
      ),
      ExerciseGuide(
        id = "dumbbell_curl",
        name = "Dumbbell Bicep Curl",
        muscleTargets = listOf(MuscleTarget.LENGAN),
        supportedLocations = setOf(WorkoutLocation.GYM),
        poseType = ExercisePoseType.DUMBBELL_CURL,
        shortDescription = "Latihan dasar lengan menggunakan dumbbell ringan dengan kontrol penuh.",
        steps =
          listOf(
            "Berdiri tegak memegang dumbbell ringan di kedua tangan, siku rapat di sisi tubuh.",
            "Tekuk siku mengangkat beban ke arah bahu tanpa mengayunkan punggung.",
            "Turunkan beban perlahan kembali ke bawah.",
          ),
        breathingTip = "Buang napas saat mengangkat, tarik napas saat menurunkan.",
        safetyNote = "Pilih beban yang ringan agar siku tetap stabil.",
      ),

      // --- LATIHAN BARBEL GYM (WAJIB CATATAN PENDAMPING PELATIH) ---
      ExerciseGuide(
        id = "barbell_squat",
        name = "Barbell Squat",
        muscleTargets = listOf(MuscleTarget.KAKI),
        supportedLocations = setOf(WorkoutLocation.GYM),
        isBarbell = true,
        poseType = ExercisePoseType.BARBELL_SQUAT,
        shortDescription = "Latihan kekuatan kaki dengan barbel. Memerlukan pengawasan teknik yang tepat.",
        steps =
          listOf(
            "Pastikan pelatih/instruktur sudah memeriksa posisi rak dan pengunci beban.",
            "Letakkan barbel di punggung atas (bukan di tulang leher).",
            "Lakukan gerakan squat perlahan dengan punggung netral dan lutut stabil.",
            "Kembalikan barbel ke rak dengan bantuan pengawas.",
          ),
        breathingTip = "Tarik napas sebelum turun, buang napas setelah melewati titik terendah.",
        safetyNote = "Wajib didampingi pelatih/instruktur untuk menjaga postur dan keselamatan beban.",
      ),
      ExerciseGuide(
        id = "barbell_bench_press",
        name = "Barbell Bench Press",
        muscleTargets = listOf(MuscleTarget.DADA),
        supportedLocations = setOf(WorkoutLocation.GYM),
        isBarbell = true,
        poseType = ExercisePoseType.BARBELL_BENCH,
        shortDescription = "Latihan dada dengan barbel di bangku datar.",
        steps =
          listOf(
            "Berbaring di bangku datar dengan kaki menapak kuat dan pelatih bersiap di belakang.",
            "Turunkan barbel perlahan menyentuh bagian tengah dada.",
            "Dorong kembali ke atas hingga lengan lurus dengan pengawasan pelatih.",
          ),
        breathingTip = "Tarik napas saat menurunkan barbel, buang napas saat mendorong.",
        safetyNote = "Wajib didampingi pelatih/spotter agar barbel tetap seimbang dan aman.",
      ),
      ExerciseGuide(
        id = "barbell_row",
        name = "Barbell Bent-Over Row",
        muscleTargets = listOf(MuscleTarget.PUNGGUNG),
        supportedLocations = setOf(WorkoutLocation.GYM),
        isBarbell = true,
        poseType = ExercisePoseType.BARBELL_ROW,
        shortDescription = "Latihan punggung dengan barbel untuk melatih kekuatan tarik.",
        steps =
          listOf(
            "Berdiri dengan lutut sedikit ditekuk dan punggung lurus condong ke depan.",
            "Tarik barbel ke arah perut bawah dengan kontrol penuh.",
            "Turunkan perlahan di bawah pengawasan pelatih untuk menjaga pinggang tetap netral.",
          ),
        breathingTip = "Buang napas saat menarik barbel, tarik napas saat menurunkan.",
        safetyNote = "Wajib didampingi pelatih untuk memastikan punggung bawah tidak membungkuk.",
      ),
    )

  fun recommendExercises(profile: UserProfile): List<RecommendedExercise> {
    val filtered =
      allExercises.filter { exercise ->
        val matchesLocation = profile.location in exercise.supportedLocations
        val matchesMuscle = profile.targetMuscle in exercise.muscleTargets
        val matchesBar =
          if (exercise.requiresPullUpBar && profile.location == WorkoutLocation.RUMAH) {
            profile.hasPullUpBar
          } else {
            true
          }
        // In Gym mode, show machines/basic first and barbell only with coach warning;
        // For Seluruh Tubuh in Gym, focus on safe machines & basic exercises so it's balanced.
        val includeBarbell =
          if (exercise.isBarbell) {
            profile.location == WorkoutLocation.GYM && profile.targetMuscle != MuscleTarget.SELURUH_TUBUH
          } else {
            true
          }
        matchesLocation && matchesMuscle && matchesBar && includeBarbell
      }

    // Sort so basic/machines come first and barbell exercises appear last with coach warning
    val sorted =
      filtered.sortedWith(
        compareBy<ExerciseGuide> { it.isBarbell }.thenBy { it.requiresPullUpBar }
      )

    return sorted.map { guide -> buildRecommendedExercise(guide, profile) }
  }

  private fun buildRecommendedExercise(
    guide: ExerciseGuide,
    profile: UserProfile,
  ): RecommendedExercise {
    val (sets, reps, repRangeLabel, secHold) =
      if (profile.needsLightSafetyPlan) {
        when (profile.level) {
          FitnessLevel.PEMULA -> Quad(2, 8, "8–12 rep (ringan)", 20)
          FitnessLevel.MENENGAH -> Quad(3, 10, "8–12 rep (ringan)", 25)
          FitnessLevel.LANJUT -> Quad(3, 12, "8–12 rep (ringan)", 30)
        }
      } else {
        when (profile.level) {
          FitnessLevel.PEMULA -> Quad(3, 10, "8–12 rep", 25)
          FitnessLevel.MENENGAH -> Quad(3, 12, "12–15 rep", 40)
          FitnessLevel.LANJUT -> Quad(4, 15, "15–20 rep", 50)
        }
      }

    val finalValue = if (guide.isIsometricSeconds) secHold else reps
    val finalLabel =
      if (guide.isIsometricSeconds) {
        "$secHold detik"
      } else {
        repRangeLabel
      }

    val badge =
      when {
        guide.isBarbell -> "Wajib didampingi pelatih"
        guide.requiresPullUpBar -> "Jika ada palang"
        profile.needsLightSafetyPlan -> "Repetisi ringan aman"
        else -> null
      }

    return RecommendedExercise(
      guide = guide,
      sets = sets,
      repsOrSeconds = finalValue,
      repRangeLabel = finalLabel,
      restSeconds = profile.restTimerSeconds.coerceIn(60, 90),
      badgeNote = badge,
    )
  }

  fun generateWarmup(): List<WarmupCooldownStep> =
    listOf(
      WarmupCooldownStep(
        title = "Jalan di Tempat Santai",
        durationSeconds = 60,
        instruction = "Ayunkan lengan secara alami dan bernapas dalam untuk menaikkan suhu tubuh.",
      ),
      WarmupCooldownStep(
        title = "Putar Bahu & Lengan",
        durationSeconds = 60,
        instruction = "Putar bahu ke depan 30 detik lalu ke belakang 30 detik secara perlahan.",
      ),
      WarmupCooldownStep(
        title = "Rotasi Pinggul & Batang Tubuh",
        durationSeconds = 60,
        instruction = "Putar pinggul perlahan searah dan berlawanan jarum jam untuk melenturkan punggung.",
      ),
      WarmupCooldownStep(
        title = "Ayunan Kaki & Pergelangan",
        durationSeconds = 60,
        instruction = "Ayunkan kaki ke depan-belakang secara bergantian dan putar pergelangan kaki.",
      ),
      WarmupCooldownStep(
        title = "Jumping Jack Ringan / Step Touch",
        durationSeconds = 60,
        instruction = "Lakukan langkah samping atau jumping jack pelan untuk menyiapkan otot utama.",
      ),
    )

  fun generateCooldown(): List<WarmupCooldownStep> =
    listOf(
      WarmupCooldownStep(
        title = "Peregangan Paha Depan (Quad Stretch)",
        durationSeconds = 60,
        instruction = "Tarik pergelangan kaki ke belakang secara perlahan 30 detik tiap sisi.",
      ),
      WarmupCooldownStep(
        title = "Peregangan Hamstring & Betis",
        durationSeconds = 60,
        instruction = "Luruskan satu kaki ke depan, bungkukkan badan ringan hingga terasa tarikan nyaman.",
      ),
      WarmupCooldownStep(
        title = "Peregangan Dada & Bahu",
        durationSeconds = 60,
        instruction = "Satukan kedua tangan di belakang punggung lalu busungkan dada perlahan.",
      ),
      WarmupCooldownStep(
        title = "Peregangan Punggung (Child's Pose)",
        durationSeconds = 60,
        instruction = "Duduk di atas tumit, rentangkan tangan ke depan di lantai untuk merilekskan tulang belakang.",
      ),
      WarmupCooldownStep(
        title = "Pernapasan Dalam Pemulihan",
        durationSeconds = 60,
        instruction = "Tarik napas 4 detik lewat hidung, tahan 2 detik, hembuskan pelan 6 detik lewat mulut.",
      ),
    )

  fun analyzeBodyCondition(profile: UserProfile): com.example.domain.model.BodyAnalysis {
    val hMeters = (profile.heightCm.coerceIn(100, 230)) / 100f
    val bmi = profile.weightKg.toFloat() / (hMeters * hMeters)

    // Age-aware healthy BMI bounds
    val (minBmi, maxBmi) =
      when {
        profile.ageYears < 14 -> 15.8f to 22.0f
        profile.ageYears < 17 -> 17.0f to 23.5f
        else -> 18.5f to 24.9f
      }

    val idealMinKg = kotlin.math.round(minBmi * hMeters * hMeters).toInt().coerceAtLeast(30)
    val idealMaxKg = kotlin.math.round(maxBmi * hMeters * hMeters).toInt().coerceAtLeast(idealMinKg + 4)

    val status =
      when {
        bmi < minBmi || profile.weightKg < 45 -> com.example.domain.model.BodyWeightStatus.KURANG
        bmi <= maxBmi -> com.example.domain.model.BodyWeightStatus.IDEAL
        bmi <= maxBmi + 3.5f -> com.example.domain.model.BodyWeightStatus.BERLEBIH
        else -> com.example.domain.model.BodyWeightStatus.OBESITAS
      }

    val isIdeal = status == com.example.domain.model.BodyWeightStatus.IDEAL

    val nutritionGoal =
      when (status) {
        com.example.domain.model.BodyWeightStatus.KURANG ->
          com.example.domain.model.NutritionGoal.BULKING
        com.example.domain.model.BodyWeightStatus.IDEAL ->
          com.example.domain.model.NutritionGoal.MAINTENANCE
        com.example.domain.model.BodyWeightStatus.BERLEBIH,
        com.example.domain.model.BodyWeightStatus.OBESITAS ->
          com.example.domain.model.NutritionGoal.DIET_SEHAT
      }

    val summaryTitle =
      when (nutritionGoal) {
        com.example.domain.model.NutritionGoal.BULKING ->
          "BB Kurang dari Ideal → Disarankan Bulking Sehat"
        com.example.domain.model.NutritionGoal.MAINTENANCE ->
          "TB & BB Sudah Ideal → Fokus Bentuk Otot (Maintenance)"
        com.example.domain.model.NutritionGoal.DIET_SEHAT ->
          if (profile.isUnder17) "BB Sedikit Berlebih → Jaga Pola Makan & Aktif Gerak"
          else "BB di Atas Ideal → Disarankan Diet Sehat (Defisit Ringan)"
      }

    val bmiText = String.format(java.util.Locale.getDefault(), "%.1f", bmi)
    val statusExplanation =
      "Untuk usia ${profile.ageYears} tahun dengan tinggi ${profile.heightCm} cm, berat idealmu berada di kisaran $idealMinKg–$idealMaxKg kg (IMT saat ini: $bmiText)."

    val nutritionAdvice =
      when (nutritionGoal) {
        com.example.domain.model.NutritionGoal.BULKING ->
          "Perlu bulking sehat: tambah porsi makan bergizi (surplus +300 kkal/hari). Makan 3 kali sehari + 2 camilan padat gizi (telur, ayam/ikan, nasi, susu, pisang, kacang) serta tidur cukup 8–9 jam."
        com.example.domain.model.NutritionGoal.MAINTENANCE ->
          "Tidak perlu diet ketat maupun bulking ekstrem. Cukupi protein harian (telur, tempe, ayam, ikan), karbohidrat kompleks, sayur, air 2L/hari, dan tidur 7–9 jam agar otot berkembang."
        com.example.domain.model.NutritionGoal.DIET_SEHAT ->
          if (profile.isUnder17) {
            "Karena masih di bawah 17 tahun, hindari diet ekstrem. Kurangi minuman manis, gorengan, dan camilan kemasan; perbanyak sayur, protein, air putih, dan rutin bergerak."
          } else {
            "Disarankan diet sehat (defisit kalori ringan 300–400 kkal/hari): utamakan protein tinggi agar otot tetap terjaga, kurangi gula & gorengan, perbanyak serat, dan minum air cukup."
          }
      }

    return com.example.domain.model.BodyAnalysis(
      bmi = bmi,
      idealWeightMinKg = idealMinKg,
      idealWeightMaxKg = idealMaxKg,
      status = status,
      isIdeal = isIdeal,
      nutritionGoal = nutritionGoal,
      summaryTitle = summaryTitle,
      statusExplanation = statusExplanation,
      nutritionAdvice = nutritionAdvice,
    )
  }

  fun generateWeeklySchedule(profile: UserProfile): com.example.domain.model.WeeklyWorkoutSchedule {
    val analysis = analyzeBodyCondition(profile)
    val freq = if (profile.weeklyTargetDays >= 4) 4 else 3
    val restSec = profile.restTimerSeconds.coerceIn(60, 90)

    fun pickExercises(ids: List<String>, fallbackTarget: MuscleTarget): List<RecommendedExercise> {
      val byId =
        ids.mapNotNull { id ->
          val guide = allExercises.find { it.id == id } ?: return@mapNotNull null
          val allowedLoc = profile.location in guide.supportedLocations
          val allowedBar =
            if (guide.requiresPullUpBar && profile.location == WorkoutLocation.RUMAH) {
              profile.hasPullUpBar
            } else true
          if (allowedLoc && allowedBar) buildRecommendedExercise(guide, profile) else null
        }
      return byId.ifEmpty { recommendExercises(profile.copy(targetMuscle = fallbackTarget)) }
    }

    val days =
      if (freq == 3) {
        val upperIds =
          if (profile.location == WorkoutLocation.RUMAH) {
            listOf("push_up", "pike_push_up", "tricep_dip", "plank")
          } else {
            listOf("chest_press_machine", "shoulder_press_machine", "lat_pulldown", "plank")
          }
        val lowerIds =
          if (profile.location == WorkoutLocation.RUMAH) {
            listOf("squat", "lunges", "sit_up", "plank")
          } else {
            listOf("leg_press", "squat", "cable_crunch", "plank")
          }
        val fullIds =
          if (profile.location == WorkoutLocation.RUMAH) {
            listOf("squat", "push_up", "pull_up", "superman_hold", "sit_up")
          } else {
            listOf("leg_press", "chest_press_machine", "seated_row", "dumbbell_curl", "cable_crunch")
          }

        listOf(
          com.example.domain.model.ScheduledDayPlan(
            dayNumber = 1,
            dayName = "Senin",
            isRestDay = false,
            focusTitle = "Tubuh Atas & Perut (Upper + Core)",
            focusDescription =
              "Melatih kekuatan otot dada, bahu, lengan, dan otot inti perut secara seimbang.",
            estimatedMinutes = 30,
            restBetweenSetsSeconds = restSec,
            exercises = pickExercises(upperIds, MuscleTarget.DADA),
          ),
          restDayPlan(2, "Selasa", "Jeda pemulihan otot tubuh atas. Jalan santai 15 menit & tidur cukup."),
          com.example.domain.model.ScheduledDayPlan(
            dayNumber = 3,
            dayName = "Rabu",
            isRestDay = false,
            focusTitle = "Tubuh Bawah & Perut (Lower + Core)",
            focusDescription =
              "Memperkuat otot paha depan, paha belakang, bokong, serta stabilitas perut.",
            estimatedMinutes = 30,
            restBetweenSetsSeconds = restSec,
            exercises = pickExercises(lowerIds, MuscleTarget.KAKI),
          ),
          restDayPlan(4, "Kamis", "Jeda 1 hari agar otot kaki pulih dan terhindar dari cedera."),
          com.example.domain.model.ScheduledDayPlan(
            dayNumber = 5,
            dayName = "Jumat",
            isRestDay = false,
            focusTitle = "Seluruh Tubuh & Punggung (Full Body)",
            focusDescription =
              "Kombinasi gerakan punggung, dada, kaki, dan inti untuk kebugaran menyeluruh.",
            estimatedMinutes = 35,
            restBetweenSetsSeconds = restSec,
            exercises = pickExercises(fullIds, MuscleTarget.SELURUH_TUBUH),
          ),
          restDayPlan(6, "Sabtu", "Istirahat aktif: peregangan ringan, cukupi nutrisi dan hidrasi."),
          restDayPlan(7, "Minggu", "Istirahat penuh untuk persiapan jadwal latihan minggu depan."),
        )
      } else {
        val pushIds =
          if (profile.location == WorkoutLocation.RUMAH) {
            listOf("push_up", "pike_push_up", "tricep_dip")
          } else {
            listOf("chest_press_machine", "shoulder_press_machine", "push_up")
          }
        val lowerCoreIds =
          if (profile.location == WorkoutLocation.RUMAH) {
            listOf("squat", "lunges", "plank", "sit_up")
          } else {
            listOf("leg_press", "squat", "cable_crunch", "plank")
          }
        val pullIds =
          if (profile.location == WorkoutLocation.RUMAH) {
            listOf("pull_up", "superman_hold", "push_up")
          } else {
            listOf("lat_pulldown", "seated_row", "dumbbell_curl")
          }
        val conditioningIds =
          if (profile.location == WorkoutLocation.RUMAH) {
            listOf("squat", "lunges", "push_up", "plank")
          } else {
            listOf("leg_press", "chest_press_machine", "lat_pulldown", "plank")
          }

        listOf(
          com.example.domain.model.ScheduledDayPlan(
            dayNumber = 1,
            dayName = "Senin",
            isRestDay = false,
            focusTitle = "Upper Push (Dada, Bahu, Tricep)",
            focusDescription =
              "Fokus gerakan dorong untuk membangun kekuatan dada, bahu depan, dan lengan belakang.",
            estimatedMinutes = 25,
            restBetweenSetsSeconds = restSec,
            exercises = pickExercises(pushIds, MuscleTarget.DADA),
          ),
          com.example.domain.model.ScheduledDayPlan(
            dayNumber = 2,
            dayName = "Selasa",
            isRestDay = false,
            focusTitle = "Lower & Perut (Kaki & Core)",
            focusDescription =
              "Melatih kekuatan otot kaki, keseimbangan tubuh bawah, dan ketahanan perut.",
            estimatedMinutes = 30,
            restBetweenSetsSeconds = restSec,
            exercises = pickExercises(lowerCoreIds, MuscleTarget.KAKI),
          ),
          restDayPlan(3, "Rabu", "Istirahat tengah minggu agar otot pulih dan tidak kelelahan."),
          com.example.domain.model.ScheduledDayPlan(
            dayNumber = 4,
            dayName = "Kamis",
            isRestDay = false,
            focusTitle = "Upper Pull (Punggung & Bisep)",
            focusDescription =
              "Fokus gerakan tarik untuk memperbaiki postur punggung dan melatih otot lengan depan.",
            estimatedMinutes = 25,
            restBetweenSetsSeconds = restSec,
            exercises = pickExercises(pullIds, MuscleTarget.PUNGGUNG),
          ),
          com.example.domain.model.ScheduledDayPlan(
            dayNumber = 5,
            dayName = "Jumat",
            isRestDay = false,
            focusTitle = "Full Body & Stamina",
            focusDescription =
              "Latihan gabungan seluruh tubuh untuk membakar energi dan meningkatkan daya tahan.",
            estimatedMinutes = 30,
            restBetweenSetsSeconds = restSec,
            exercises = pickExercises(conditioningIds, MuscleTarget.SELURUH_TUBUH),
          ),
          restDayPlan(6, "Sabtu", "Hari istirahat: jaga pola makan sesuai target dan tidur cukup."),
          restDayPlan(7, "Minggu", "Istirahat total dan peregangan ringan sebelum memulai minggu baru."),
        )
      }

    return com.example.domain.model.WeeklyWorkoutSchedule(
      daysPerWeek = freq,
      location = profile.location,
      level = profile.level,
      bodyAnalysis = analysis,
      days = days,
    )
  }

  private fun restDayPlan(
    dayNumber: Int,
    dayName: String,
    advice: String,
  ): com.example.domain.model.ScheduledDayPlan =
    com.example.domain.model.ScheduledDayPlan(
      dayNumber = dayNumber,
      dayName = dayName,
      isRestDay = true,
      focusTitle = "Istirahat & Pemulihan",
      focusDescription = advice,
      estimatedMinutes = 0,
      restBetweenSetsSeconds = 0,
      exercises = emptyList(),
    )

  private data class Quad(
    val sets: Int,
    val reps: Int,
    val rangeLabel: String,
    val holdSeconds: Int,
  )
}

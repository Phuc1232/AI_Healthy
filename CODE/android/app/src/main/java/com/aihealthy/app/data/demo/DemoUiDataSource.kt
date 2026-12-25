package com.aihealthy.app.data.demo

import com.aihealthy.app.domain.model.ActivityLevel
import com.aihealthy.app.domain.model.AiConversationSummary
import com.aihealthy.app.domain.model.BiologicalSex
import com.aihealthy.app.domain.model.CalorieFloorMode
import com.aihealthy.app.domain.model.CatalogFoodItem
import com.aihealthy.app.domain.model.ChatMessage
import com.aihealthy.app.domain.model.DailyEnergySnapshot
import com.aihealthy.app.domain.model.DetectedFoodDraft
import com.aihealthy.app.domain.model.EnergyStatEntry
import com.aihealthy.app.domain.model.ExerciseCatalogItem
import com.aihealthy.app.domain.model.FitnessGoal
import com.aihealthy.app.domain.model.FoodItem
import com.aihealthy.app.domain.model.FoodSourceType
import com.aihealthy.app.domain.model.FoodUnitOption
import com.aihealthy.app.domain.model.JournalEntry
import com.aihealthy.app.domain.model.JournalEntryType
import com.aihealthy.app.domain.model.MacroNutrients
import com.aihealthy.app.domain.model.MealGroup
import com.aihealthy.app.domain.model.MealType
import com.aihealthy.app.domain.model.UserProfile
import com.aihealthy.app.domain.model.WeightRecord
import com.aihealthy.app.domain.model.WorkoutIntensity
import com.aihealthy.app.domain.model.WorkoutLog

/**
 * Isolated sample fixtures strictly for @Preview and interactive UI walkthrough before backend wiring.
 * Do not reference this object from production ViewModels or repositories once /api/v1 is connected.
 */
object DemoUiDataSource {

    val sampleProfile = UserProfile(
        fullName = "Minh Anh",
        email = "minhanh@example.com",
        birthDate = "2002-05-15",
        sex = BiologicalSex.FEMALE,
        heightCm = 162,
        currentWeightKg = 57.6,
        targetWeightKg = 54.0,
        activityLevel = ActivityLevel.LIGHTLY_ACTIVE,
        goal = FitnessGoal.LOSE_WEIGHT,
        eatBackRatio = 0.75,
        calorieFloorMode = CalorieFloorMode.WARN,
        minCalorieFloorKcal = 1200,
        aiImageConsentGranted = true
    )

    val sampleTargetMacros = MacroNutrients(
        proteinG = 105.0,
        carbsG = 175.0,
        fatG = 50.0
    )

    val sampleEnergySnapshot = DailyEnergySnapshot(
        dateLabel = "Hôm nay, 19/12",
        baseTdeeKcal = 1790,
        exerciseBurnKcal = 320,
        goalDeltaKcal = -500,
        eatBackRatio = 0.75,
        intakeKcal = 1185,
        minCalorieFloorKcal = 1200,
        floorMode = CalorieFloorMode.WARN
    )

    val sampleMeals = listOf(
        MealGroup(
            type = MealType.BREAKFAST,
            items = listOf(
                FoodItem(
                    id = "f1",
                    name = "Phở gà ta (ít bánh)",
                    portionLabel = "1 tô vừa (380g)",
                    grams = 380.0,
                    kcal = 390,
                    macros = MacroNutrients(proteinG = 28.0, carbsG = 48.0, fatG = 9.0),
                    isAiEstimated = true
                )
            )
        ),
        MealGroup(
            type = MealType.LUNCH,
            items = listOf(
                FoodItem(
                    id = "f2",
                    name = "Cơm gạo lứt",
                    portionLabel = "1 chén (150g)",
                    grams = 150.0,
                    kcal = 175,
                    macros = MacroNutrients(proteinG = 4.0, carbsG = 36.0, fatG = 1.5)
                ),
                FoodItem(
                    id = "f3",
                    name = "Ức gà áp chảo",
                    portionLabel = "160g",
                    grams = 160.0,
                    kcal = 265,
                    macros = MacroNutrients(proteinG = 46.0, carbsG = 0.0, fatG = 6.5)
                ),
                FoodItem(
                    id = "f4",
                    name = "Rau cải luộc & dầu ô liu",
                    portionLabel = "1 đĩa nhỏ (140g)",
                    grams = 140.0,
                    kcal = 115,
                    macros = MacroNutrients(proteinG = 3.0, carbsG = 7.0, fatG = 8.0)
                )
            )
        ),
        MealGroup(
            type = MealType.DINNER,
            items = emptyList()
        ),
        MealGroup(
            type = MealType.SNACK,
            items = listOf(
                FoodItem(
                    id = "f5",
                    name = "Sữa chua Hy Lạp & việt quất",
                    portionLabel = "1 hộp (150g)",
                    grams = 150.0,
                    kcal = 240,
                    macros = MacroNutrients(proteinG = 14.0, carbsG = 26.0, fatG = 8.5)
                )
            )
        )
    )

    val sampleDetectedDrafts = listOf(
        DetectedFoodDraft(
            id = "d1",
            name = "Cơm tấm sườn nướng",
            grams = 240.0,
            unitOptions = listOf(
                FoodUnitOption("đĩa vừa", 240.0),
                FoodUnitOption("chén cơm", 150.0)
            ),
            selectedUnitIndex = 0,
            selectedUnitQuantity = 1.0,
            kcalPer100g = 175.0,
            proteinPer100g = 9.5,
            carbsPer100g = 22.0,
            fatPer100g = 5.5,
            confidenceLabel = "Độ tin cậy cao"
        ),
        DetectedFoodDraft(
            id = "d2",
            name = "Trứng ốp la",
            grams = 55.0,
            unitOptions = listOf(
                FoodUnitOption("quả", 55.0)
            ),
            selectedUnitIndex = 0,
            selectedUnitQuantity = 1.0,
            kcalPer100g = 196.0,
            proteinPer100g = 13.6,
            carbsPer100g = 0.8,
            fatPer100g = 15.0,
            confidenceLabel = "Độ tin cậy cao"
        ),
        DetectedFoodDraft(
            id = "d3",
            name = "Nước mắm pha (chưa rõ công thức)",
            grams = 15.0,
            unitOptions = listOf(
                FoodUnitOption("muỗng canh", 15.0)
            ),
            selectedUnitIndex = 0,
            selectedUnitQuantity = 1.0,
            kcalPer100g = null,
            proteinPer100g = null,
            carbsPer100g = null,
            fatPer100g = null,
            confidenceLabel = "Thiếu dữ liệu dinh dưỡng"
        )
    )

    val exerciseCatalog = listOf(
        ExerciseCatalogItem("e1", "Đi bộ nhanh", "Cardio", 4.3, WorkoutIntensity.LIGHT),
        ExerciseCatalogItem("e2", "Chạy bộ ngoài trời", "Cardio", 8.0, WorkoutIntensity.VIGOROUS),
        ExerciseCatalogItem("e3", "Đạp xe", "Cardio", 6.8, WorkoutIntensity.MODERATE),
        ExerciseCatalogItem("e4", "Bơi lội", "Cardio", 7.0, WorkoutIntensity.MODERATE),
        ExerciseCatalogItem("e5", "Tập tạ", "Sức mạnh", 5.0, WorkoutIntensity.MODERATE),
        ExerciseCatalogItem("e6", "Yoga", "Linh hoạt", 2.8, WorkoutIntensity.LIGHT),
        ExerciseCatalogItem("e7", "Nhảy dây", "Cardio", 9.8, WorkoutIntensity.VIGOROUS)
    )

    val sampleWorkouts = listOf(
        WorkoutLog(
            id = "w1",
            exerciseName = "Chạy bộ ngoài trời",
            category = "Cardio",
            timeLabel = "06:15",
            durationMinutes = 35,
            intensity = WorkoutIntensity.MODERATE,
            grossMet = 8.0,
            referenceWeightKg = 57.6,
            estimatedBurnKcal = 235,
            workoutDateIso = "2026-12-19"
        ),
        WorkoutLog(
            id = "w2",
            exerciseName = "Yoga phục hồi",
            category = "Linh hoạt",
            timeLabel = "17:30",
            durationMinutes = 49,
            intensity = WorkoutIntensity.LIGHT,
            grossMet = 2.8,
            referenceWeightKg = 57.6,
            estimatedBurnKcal = 85,
            workoutDateIso = "2026-12-19"
        )
    )

    val sampleWeightHistory = listOf(
        WeightRecord("wr1", "01/11", 59.8, "Bắt đầu theo dõi", isoDate = "2026-11-01"),
        WeightRecord("wr2", "10/11", 59.3, isoDate = "2026-11-10"),
        WeightRecord("wr3", "20/11", 58.9, isoDate = "2026-11-20"),
        WeightRecord("wr4", "30/11", 58.4, isoDate = "2026-11-30"),
        WeightRecord("wr5", "09/12", 58.0, isoDate = "2026-12-09"),
        WeightRecord("wr6", "19/12", 57.6, "Cân buổi sáng", isoDate = "2026-12-19")
    )

    val sampleWeeklyEnergyStats = listOf(
        EnergyStatEntry("wd1", "T2", intakeKcal = 1520, exerciseBurnKcal = 210, baseTdeeKcal = 1798, targetKcal = 1455),
        EnergyStatEntry("wd2", "T3", intakeKcal = 1380, exerciseBurnKcal = 0, baseTdeeKcal = 1798, targetKcal = 1298),
        EnergyStatEntry("wd3", "T4", intakeKcal = 1610, exerciseBurnKcal = 340, baseTdeeKcal = 1798, targetKcal = 1553),
        EnergyStatEntry("wd4", "T5", intakeKcal = 1420, exerciseBurnKcal = 160, baseTdeeKcal = 1798, targetKcal = 1418),
        EnergyStatEntry("wd5", "T6", intakeKcal = 1740, exerciseBurnKcal = 280, baseTdeeKcal = 1798, targetKcal = 1508),
        EnergyStatEntry("wd6", "T7", intakeKcal = 1480, exerciseBurnKcal = 390, baseTdeeKcal = 1798, targetKcal = 1590),
        EnergyStatEntry("wd7", "CN", intakeKcal = 1185, exerciseBurnKcal = 320, baseTdeeKcal = 1798, targetKcal = 1538)
    )

    val sampleMonthlyEnergyStats = listOf(
        EnergyStatEntry("wm1", "Tuần 1", intakeKcal = 1560, exerciseBurnKcal = 195, baseTdeeKcal = 1815, targetKcal = 1461),
        EnergyStatEntry("wm2", "Tuần 2", intakeKcal = 1495, exerciseBurnKcal = 240, baseTdeeKcal = 1810, targetKcal = 1490),
        EnergyStatEntry("wm3", "Tuần 3", intakeKcal = 1520, exerciseBurnKcal = 210, baseTdeeKcal = 1804, targetKcal = 1462),
        EnergyStatEntry("wm4", "Tuần 4", intakeKcal = 1476, exerciseBurnKcal = 243, baseTdeeKcal = 1798, targetKcal = 1480)
    )

    val sampleJournalEntries = listOf(
        JournalEntry("j1", "06:15", "Chạy bộ ngoài trời", "35 phút · Net MET", -235, JournalEntryType.ACTIVITY, sourceId = "w1"),
        JournalEntry("j2", "07:20", "Phở gà ta (ít bánh)", "Bữa sáng · 1 tô vừa", +390, JournalEntryType.FOOD, sourceId = "f1", mealType = MealType.BREAKFAST),
        JournalEntry("j3", "12:10", "Cơm gạo lứt + Ức gà + Rau", "Bữa trưa · 3 món", +555, JournalEntryType.FOOD, mealType = MealType.LUNCH),
        JournalEntry("j4", "15:40", "Sữa chua Hy Lạp & việt quất", "Bữa phụ · 1 hộp", +240, JournalEntryType.FOOD, sourceId = "f5", mealType = MealType.SNACK),
        JournalEntry("j5", "17:30", "Yoga phục hồi", "49 phút · Net MET", -85, JournalEntryType.ACTIVITY, sourceId = "w2")
    )

    val sampleFoodCatalog = listOf(
        CatalogFoodItem(
            id = "cf1",
            name = "Cơm trắng nấu chín",
            sourceType = FoodSourceType.VN_TABLE,
            unitOptions = listOf(FoodUnitOption("chén cơm", 150.0), FoodUnitOption("nửa chén", 75.0)),
            kcalPer100g = 130.0,
            proteinPer100g = 2.7,
            carbsPer100g = 28.2,
            fatPer100g = 0.3
        ),
        CatalogFoodItem(
            id = "cf2",
            name = "Cơm gạo lứt",
            sourceType = FoodSourceType.VN_TABLE,
            unitOptions = listOf(FoodUnitOption("chén cơm", 150.0)),
            kcalPer100g = 117.0,
            proteinPer100g = 2.6,
            carbsPer100g = 24.0,
            fatPer100g = 1.0
        ),
        CatalogFoodItem(
            id = "cf3",
            name = "Phở gà ta (ít bánh)",
            sourceType = FoodSourceType.VN_TABLE,
            unitOptions = listOf(FoodUnitOption("tô vừa", 380.0), FoodUnitOption("tô lớn", 480.0)),
            kcalPer100g = 103.0,
            proteinPer100g = 7.4,
            carbsPer100g = 12.6,
            fatPer100g = 2.4
        ),
        CatalogFoodItem(
            id = "cf4",
            name = "Bún bò Huế",
            sourceType = FoodSourceType.VN_TABLE,
            unitOptions = listOf(FoodUnitOption("tô vừa", 450.0)),
            kcalPer100g = 118.0,
            proteinPer100g = 6.8,
            carbsPer100g = 13.0,
            fatPer100g = 4.2
        ),
        CatalogFoodItem(
            id = "cf5",
            name = "Cơm tấm sườn nướng",
            sourceType = FoodSourceType.VN_TABLE,
            unitOptions = listOf(FoodUnitOption("đĩa vừa", 240.0), FoodUnitOption("đĩa lớn", 320.0)),
            kcalPer100g = 175.0,
            proteinPer100g = 9.5,
            carbsPer100g = 22.0,
            fatPer100g = 5.5
        ),
        CatalogFoodItem(
            id = "cf6",
            name = "Rau cải luộc",
            sourceType = FoodSourceType.VN_TABLE,
            unitOptions = listOf(FoodUnitOption("đĩa nhỏ", 140.0), FoodUnitOption("chén", 100.0)),
            kcalPer100g = 22.0,
            proteinPer100g = 2.0,
            carbsPer100g = 3.2,
            fatPer100g = 0.2
        ),
        CatalogFoodItem(
            id = "cf7",
            name = "Ức gà áp chảo (không da)",
            sourceType = FoodSourceType.USDA,
            unitOptions = listOf(FoodUnitOption("miếng vừa", 150.0)),
            kcalPer100g = 165.0,
            proteinPer100g = 31.0,
            carbsPer100g = 0.0,
            fatPer100g = 3.6
        ),
        CatalogFoodItem(
            id = "cf8",
            name = "Trứng gà luộc",
            sourceType = FoodSourceType.USDA,
            unitOptions = listOf(FoodUnitOption("quả", 55.0)),
            kcalPer100g = 155.0,
            proteinPer100g = 12.6,
            carbsPer100g = 1.1,
            fatPer100g = 10.6
        ),
        CatalogFoodItem(
            id = "cf9",
            name = "Sữa chua Hy Lạp không đường",
            sourceType = FoodSourceType.USDA,
            unitOptions = listOf(FoodUnitOption("hộp", 150.0), FoodUnitOption("muỗng canh", 30.0)),
            kcalPer100g = 73.0,
            proteinPer100g = 9.9,
            carbsPer100g = 3.9,
            fatPer100g = 1.9
        ),
        CatalogFoodItem(
            id = "cf10",
            name = "Yến mạch cán dẹt (khô)",
            sourceType = FoodSourceType.USDA,
            unitOptions = listOf(FoodUnitOption("muỗng canh", 15.0), FoodUnitOption("chén nhỏ", 45.0)),
            kcalPer100g = 379.0,
            proteinPer100g = 13.2,
            carbsPer100g = 67.7,
            fatPer100g = 6.5
        ),
        CatalogFoodItem(
            id = "cf11",
            name = "Sinh tố chuối whey nhà làm",
            sourceType = FoodSourceType.USER_CUSTOM,
            unitOptions = listOf(FoodUnitOption("ly vừa", 320.0)),
            kcalPer100g = 92.0,
            proteinPer100g = 9.4,
            carbsPer100g = 11.2,
            fatPer100g = 1.1,
            isOwnedByUser = true
        )
    )

    val sampleChatMessages = listOf(
        ChatMessage(
            id = "m1",
            isUser = false,
            content = "Chào Minh Anh! Hôm nay bạn đã nạp khoảng 1.185 kcal (đã xác nhận) và tiêu hao ước tính 320 kcal từ 2 buổi tập. Bạn cần gợi ý gì cho bữa tối?",
            timestampLabel = "18:02",
            sourceBadge = "Tổng hợp dữ liệu đã ghi + ước tính"
        ),
        ChatMessage(
            id = "m2",
            isUser = true,
            content = "Bữa tối mình nên ưu tiên nhóm chất nào để cân đối hôm nay?",
            timestampLabel = "18:03"
        ),
        ChatMessage(
            id = "m3",
            isUser = false,
            content = "Hiện lượng đạm đã đạt khoảng 95/105g, còn dư khoảng 353 kcal ước tính theo mục tiêu động (-500 kcal, tính bù 75% calo vận động). Một bữa tối nhẹ giàu rau xanh, khoảng 100g cá/đậu phụ và tinh bột vừa phải sẽ phù hợp hơn. Lưu ý: đây là gợi ý dinh dưỡng tham khảo, không thay thế tư vấn y tế.",
            timestampLabel = "18:03",
            sourceBadge = "Gợi ý ước tính"
        )
    )

    val sampleConversations = listOf(
        AiConversationSummary(
            id = "conv-1",
            title = "Cân đối bữa tối hôm nay",
            updatedLabel = "18:03 · Hôm nay",
            messages = sampleChatMessages
        ),
        AiConversationSummary(
            id = "conv-2",
            title = "Tư vấn tỷ lệ bù calo tập luyện",
            updatedLabel = "18/12",
            messages = listOf(
                ChatMessage(
                    id = "c2-m1",
                    isUser = true,
                    content = "Mình đang giảm cân thì nên chọn tỷ lệ bù calo tập bao nhiêu?",
                    timestampLabel = "20:15"
                ),
                ChatMessage(
                    id = "c2-m2",
                    isUser = false,
                    content = "Theo thiết lập an toàn khi giảm cân, mức 50% hoặc 75% giúp giữ nhịp thâm hụt ổn định vì calo tập Net MET luôn có sai số ước tính. Bạn vẫn thấy đủ 100% calo vận động ở tab Vận động.",
                    timestampLabel = "20:15",
                    sourceBadge = "Gợi ý ước tính"
                )
            )
        )
    )
}

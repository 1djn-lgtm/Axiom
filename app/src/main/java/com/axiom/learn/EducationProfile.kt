package com.axiom.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal data class EducationProfile(
    val countryCode: String = "RU",
    val institutionType: String = "SCHOOL",
    val institutionName: String = "",
    val classLevel: Int = 1,
    val studyProgram: String = "GENERAL",
    val studyLanguage: String = "RU",
    val examGoal: String = "NONE"
) {
    fun normalized(): EducationProfile {
        val country = countryCode.takeIf { it in setOf("RU", "RO", "INTL") } ?: "RU"
        val type = institutionType.takeIf { it in setOf("SCHOOL", "LYCEUM", "COLLEGE", "UNIVERSITY", "TUTORING", "HOME") } ?: "SCHOOL"
        val allowedGoals = when (country) {
            "RU" -> setOf("NONE", "SCHOOL", "OGE_EGE", "OLYMPIAD", "UNIVERSITY")
            "RO" -> setOf("NONE", "SCHOOL", "BAC", "OLYMPIAD", "UNIVERSITY")
            else -> setOf("NONE", "SCHOOL", "IB", "OLYMPIAD", "UNIVERSITY")
        }
        val profile = copy(
            countryCode = country,
            institutionType = type,
            institutionName = institutionName.trim().take(100),
            studyProgram = studyProgram.takeIf { it in setOf("GENERAL", "SCIENCE", "TECH", "HUMANITIES", "ECONOMICS", "ARTS", "VOCATIONAL") } ?: "GENERAL",
            studyLanguage = studyLanguage.takeIf { it in setOf("RU", "RO", "EN", "OTHER") } ?: "OTHER",
            examGoal = examGoal.takeIf { it in allowedGoals } ?: "NONE"
        )
        val levels = profile.availableLevels().map { it.first }
        return profile.copy(classLevel = classLevel.takeIf { it in levels } ?: levels.first())
    }

    fun availableLevels(): List<Pair<Int, String>> = when (institutionType) {
        "COLLEGE" -> (1..if (countryCode == "RO") 3 else 4).map { it to "Курс $it" }
        "UNIVERSITY" -> (1..6).map { it to "Курс $it" }
        "LYCEUM" -> if (countryCode == "RO") (5..12).map { it to "Класс $it" } else (5..11).map { it to "Класс $it" }
        "SCHOOL" -> when (countryCode) {
            "RU" -> (1..11).map { it to "$it класс" }
            "RO" -> (0..12).map { if (it == 0) it to "Подготовительный" else it to "Clasa $it" }
            else -> (1..12).map { it to "Класс $it" }
        }
        else -> (1..12).map { it to "Уровень $it" }
    }

    /** Existing adaptive bank levels: 1–11 school, 12 college, 13 university, 14 olympiad. */
    val learningGrade: Int
        get() = when (institutionType) {
            "COLLEGE" -> 12
            "UNIVERSITY" -> 13
            else -> when {
                institutionType == "SCHOOL" && countryCode == "RO" && classLevel == 0 -> 1
                institutionType == "SCHOOL" && countryCode == "RO" && classLevel == 12 -> 11
                else -> classLevel.coerceIn(1, 11)
            }
        }

    val curriculumGrade: Int
        get() = classLevel.coerceAtLeast(0)

    fun routeLabel(lang: Lang): String = when {
        institutionType == "COLLEGE" -> tr(lang, "Профессиональное / среднее специальное образование", "Vocational / further education", "职业 / 专科教育")
        institutionType == "UNIVERSITY" -> tr(lang, "Высшее образование", "Higher education", "高等教育")
        countryCode == "RO" && classLevel == 0 -> tr(lang, "Румыния • подготовительный класс", "Romania • preparatory grade", "罗马尼亚 • 预备班")
        countryCode == "RO" && classLevel in 1..4 -> tr(lang, "Румыния • Învățământ primar", "Romania • primary education", "罗马尼亚 • 小学阶段")
        countryCode == "RO" && classLevel in 5..8 -> tr(lang, "Румыния • Gimnaziu", "Romania • lower secondary", "罗马尼亚 • 初中阶段")
        countryCode == "RO" && classLevel in 9..12 -> tr(lang, "Румыния • Liceu", "Romania • upper secondary", "罗马尼亚 • 高中阶段")
        countryCode == "RU" && classLevel in 1..4 -> tr(lang, "Россия • НОО", "Russia • primary general education", "俄罗斯 • 小学阶段")
        countryCode == "RU" && classLevel in 5..9 -> tr(lang, "Россия • ООО", "Russia • basic general education", "俄罗斯 • 基础教育阶段")
        countryCode == "RU" && classLevel in 10..11 -> tr(lang, "Россия • СОО", "Russia • secondary general education", "俄罗斯 • 中学阶段")
        else -> tr(lang, "Международная / индивидуальная программа", "International / individual pathway", "国际 / 个性化课程")
    }

    fun cloudFields(): Map<String, Any> {
        val profile = normalized()
        return mapOf(
            "educationCountry" to profile.countryCode,
            "institutionType" to profile.institutionType,
            "institutionName" to profile.institutionName,
            "classLevel" to profile.classLevel,
            "studyProgram" to profile.studyProgram,
            "studyLanguage" to profile.studyLanguage,
            "examGoal" to profile.examGoal
        )
    }

    companion object {
        fun fromCloud(
            countryCode: String?,
            institutionType: String?,
            institutionName: String?,
            classLevel: Int?,
            studyProgram: String?,
            studyLanguage: String?,
            examGoal: String?
        ) = EducationProfile(
            countryCode = countryCode ?: "RU",
            institutionType = institutionType ?: "SCHOOL",
            institutionName = institutionName.orEmpty(),
            classLevel = classLevel ?: 7,
            studyProgram = studyProgram ?: "GENERAL",
            studyLanguage = studyLanguage ?: "RU",
            examGoal = examGoal ?: "NONE"
        ).normalized()
    }
}

@Composable
internal fun EducationProfileCard(
    lang: Lang,
    profile: EducationProfile,
    onChange: (EducationProfile) -> Unit
) {
    var expanded by remember { mutableStateOf(true) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = currentPalette.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, AxiomLine)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                tr(lang, "ТВОЁ УЧЕБНОЕ ЗАВЕДЕНИЕ", "YOUR EDUCATION PROFILE", "你的教育档案"),
                color = AxiomBlue,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            Text(
                profile.institutionName.ifBlank {
                    when (profile.institutionType) {
                        "COLLEGE" -> tr(lang, "Колледж · курс ", "College · year ", "学院 · ")
                        "UNIVERSITY" -> tr(lang, "Университет · курс ", "University · year ", "大学 · ")
                        else -> tr(lang, "Моя учебная программа · ", "My learning programme · ", "我的学习计划 · ")
                    } + profile.classLevel
                },
                color = AxiomInk,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(profile.routeLabel(lang), color = AxiomMuted, fontSize = 11.sp)
            FilterChip(
                selected = expanded,
                onClick = { expanded = !expanded },
                label = { Text(if (expanded) tr(lang, "Свернуть настройки", "Hide details", "收起设置") else tr(lang, "Изменить учебный профиль", "Edit education profile", "编辑教育档案")) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AxiomGreen.copy(alpha = .14f),
                    selectedLabelColor = AxiomGreenDark
                )
            )
            if (expanded) {
                Text(tr(lang, "Страна / система образования", "Country / education system", "国家 / 教育体系"), color = AxiomInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "RU" to tr(lang, "Россия", "Russia", "俄罗斯"),
                        "RO" to tr(lang, "Румыния", "Romania", "罗马尼亚"),
                        "INTL" to tr(lang, "Другая страна", "Other country", "其他国家")
                    ).forEach { (code, label) ->
                        FilterChip(
                            selected = profile.countryCode == code,
                            onClick = { onChange(profile.copy(countryCode = code).normalized()) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
                Text(tr(lang, "Тип учебного заведения", "Institution type", "学校类型"), color = AxiomInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "SCHOOL" to tr(lang, "Школа", "School", "学校"),
                        "LYCEUM" to tr(lang, "Лицей", "Lyceum", "专门学校"),
                        "COLLEGE" to tr(lang, "Колледж", "College / VET", "职业学院"),
                        "UNIVERSITY" to tr(lang, "ВУЗ", "University", "大学"),
                        "TUTORING" to tr(lang, "Курсы", "Tutoring", "辅导课程"),
                        "HOME" to tr(lang, "Домашнее", "Home study", "家庭学习")
                    ).forEach { (type, label) ->
                        FilterChip(
                            selected = profile.institutionType == type,
                            onClick = {
                                val changed = profile.copy(institutionType = type)
                                onChange(changed.copy(classLevel = changed.availableLevels().first().first).normalized())
                            },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
                Text(tr(lang, "Класс / курс", "Grade / year", "年级 / 学年"), color = AxiomInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    profile.availableLevels().forEach { (level, label) ->
                        FilterChip(
                            selected = profile.classLevel == level,
                            onClick = { onChange(profile.copy(classLevel = level).normalized()) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = profile.institutionName,
                    onValueChange = { onChange(profile.copy(institutionName = it.take(100))) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(tr(lang, "Название школы / колледжа / ВУЗа", "School / college / university name", "学校 / 学院名称")) },
                    supportingText = { Text(tr(lang, "Необязательно · до 100 символов", "Optional · up to 100 characters", "可选 · 最多 100 个字符")) }
                )
                Text(tr(lang, "Направление обучения", "Study programme", "学习方向"), color = AxiomInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "GENERAL" to tr(lang, "Общее", "General", "综合"),
                        "SCIENCE" to tr(lang, "Естественные науки", "Science", "自然科学"),
                        "TECH" to tr(lang, "Техническое", "Technology", "技术"),
                        "HUMANITIES" to tr(lang, "Гуманитарное", "Humanities", "人文"),
                        "ECONOMICS" to tr(lang, "Экономика", "Economics", "经济"),
                        "ARTS" to tr(lang, "Искусство", "Arts", "艺术"),
                        "VOCATIONAL" to tr(lang, "Профессия", "Vocational", "职业")
                    ).forEach { (program, label) ->
                        FilterChip(
                            selected = profile.studyProgram == program,
                            onClick = { onChange(profile.copy(studyProgram = program)) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
                Text(tr(lang, "Язык обучения", "Language of instruction", "教学语言"), color = AxiomInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("RU" to "RU", "RO" to "RO", "EN" to "EN", "OTHER" to tr(lang, "Другой", "Other", "其他")).forEach { (code, label) ->
                        FilterChip(
                            selected = profile.studyLanguage == code,
                            onClick = { onChange(profile.copy(studyLanguage = code)) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
                Text(tr(lang, "Учебная цель", "Learning goal", "学习目标"), color = AxiomInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                val availableGoals = when (profile.countryCode) {
                    "RU" -> listOf(
                        "NONE" to tr(lang, "Без экзамена", "No exam", "无考试"),
                        "SCHOOL" to tr(lang, "Школьная программа", "School curriculum", "学校课程"),
                        "OGE_EGE" to "ОГЭ / ЕГЭ",
                        "OLYMPIAD" to tr(lang, "Олимпиада", "Olympiad", "竞赛"),
                        "UNIVERSITY" to tr(lang, "Поступление", "University entry", "升学")
                    )
                    "RO" -> listOf(
                        "NONE" to tr(lang, "Без экзамена", "No exam", "无考试"),
                        "SCHOOL" to tr(lang, "Школьная программа", "School curriculum", "学校课程"),
                        "BAC" to "Bacalaureat",
                        "OLYMPIAD" to tr(lang, "Олимпиада", "Olympiad", "竞赛"),
                        "UNIVERSITY" to tr(lang, "Поступление", "University entry", "升学")
                    )
                    else -> listOf(
                        "NONE" to tr(lang, "Без экзамена", "No exam", "无考试"),
                        "SCHOOL" to tr(lang, "Общая программа", "General curriculum", "通用课程"),
                        "IB" to "IB",
                        "OLYMPIAD" to tr(lang, "Олимпиада", "Olympiad", "竞赛"),
                        "UNIVERSITY" to tr(lang, "Поступление", "University entry", "升学")
                    )
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    availableGoals.forEach { (goal, label) ->
                        FilterChip(
                            selected = profile.examGoal == goal,
                            onClick = { onChange(profile.copy(examGoal = goal)) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
                Text(
                    tr(
                        lang,
                        "Axiom подстроит уровень и метки заданий под выбранную систему. Название учреждения используется для твоего профиля и не публикуется.",
                        "Axiom uses this profile to choose the learning level and curriculum tags. Your institution name stays in your private profile.",
                        "Axiom 会根据所选体系调整学习等级和课程标签。学校名称仅保存在你的私人档案中。"
                    ),
                    color = AxiomMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

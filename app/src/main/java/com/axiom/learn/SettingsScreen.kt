package com.axiom.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal data class AxiomSettings(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val darkTheme: Boolean = true,
    val dailyReminderEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    val dailyGoal: Int = 3
)

@Composable
internal fun SettingsScreen(
    lang: Lang,
    settings: AxiomSettings,
    accountLabel: String,
    displayName: String,
    avatarId: String,
    educationProfile: EducationProfile,
    onBack: () -> Unit,
    onSettingsChange: (AxiomSettings) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onAvatarChange: (String) -> Unit,
    onEducationProfileChange: (EducationProfile) -> Unit,
    onReminderTime: () -> Unit,
    onOpenAccount: () -> Unit,
    onResetData: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, tr(lang, "Назад", "Back", "返回"), tint = AxiomInk)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(tr(lang, "Настройки", "Settings", "设置"), color = AxiomInk, fontSize = 23.sp, fontWeight = FontWeight.Black)
                    Text(tr(lang, "Сделай Axiom удобным для себя", "Make Axiom work the way you like", "按你的习惯自定义 Axiom"), color = AxiomMuted, fontSize = 11.sp)
                }
                AxiomHero(Modifier.size(62.dp), female = false, animationsEnabled = settings.animationsEnabled)
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = currentPalette.surface),
                shape = RoundedCornerShape(21.dp),
                border = BorderStroke(1.dp, AxiomLine)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(tr(lang, "АККАУНТ И ПРОГРЕСС", "ACCOUNT & PROGRESS", "账户与进度"), color = AxiomBlue, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = AxiomBlue.copy(alpha = .12f), modifier = Modifier.size(42.dp)) {
                            Icon(Icons.Filled.Person, null, tint = AxiomBlue, modifier = Modifier.padding(9.dp))
                        }
                        Column(Modifier.weight(1f).padding(start = 11.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(accountLabel, color = AxiomInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(tr(lang, "Облачная синхронизация и управление аккаунтом", "Cloud sync and account management", "云同步与账户管理"), color = AxiomMuted, fontSize = 10.sp)
                        }
                        OutlinedButton(onClick = onOpenAccount, shape = RoundedCornerShape(13.dp)) {
                            Text(tr(lang, "Открыть", "Open", "打开"), fontSize = 10.sp)
                        }
                    }
                    Divider(color = AxiomLine)
                    Text(
                        tr(lang, "Имя профиля", "Profile name", "档案名称"),
                        color = AxiomInk, fontSize = 12.sp, fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { onDisplayNameChange(it.take(24)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(tr(lang, "Как к тебе обращаться", "What should we call you?", "我们该如何称呼你？")) },
                        supportingText = {
                            Text(tr(lang, "До 24 символов. Имя можно изменить позже.", "Up to 24 characters. You can change it later.", "最多 24 个字符，之后也可以修改。"))
                        }
                    )
                    Text(
                        tr(lang, "Твой персонаж", "Your companion", "你的伙伴"),
                        color = AxiomInk, fontSize = 12.sp, fontWeight = FontWeight.Bold
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("alex" to tr(lang, "Алекс", "Alex", "Alex"), "rina" to tr(lang, "Рина", "Rina", "Rina")).forEach { (id, label) ->
                            val selected = avatarId == id
                            Surface(
                                modifier = Modifier.weight(1f).clickable { onAvatarChange(id) },
                                shape = RoundedCornerShape(15.dp),
                                color = if (selected) AxiomGreen.copy(alpha = .12f) else AxiomCanvas,
                                border = BorderStroke(1.dp, if (selected) AxiomGreen else AxiomLine)
                            ) {
                                Column(
                                    Modifier.padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    AxiomHero(
                                        Modifier.size(52.dp),
                                        female = id == "rina",
                                        animationsEnabled = settings.animationsEnabled
                                    )
                                    Text(label, color = if (selected) AxiomGreenDark else AxiomInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            EducationProfileCard(
                lang = lang,
                profile = educationProfile,
                onChange = onEducationProfileChange
            )
        }
        item {
            SettingsSection(
                title = tr(lang, "Внешний вид", "Appearance", "外观"),
                subtitle = tr(lang, "Как выглядит учебное пространство", "How your learning space looks", "学习空间的显示方式")
            ) {
                SettingToggle(
                    icon = { Icon(Icons.Filled.Bedtime, null, tint = AxiomBlue) },
                    title = tr(lang, "Тёмная тема", "Dark theme", "深色主题"),
                    description = tr(lang, "Комфортно заниматься вечером", "A softer look for evening study", "夜间学习更舒适"),
                    checked = settings.darkTheme,
                    onCheckedChange = { onSettingsChange(settings.copy(darkTheme = it)) }
                )
                Divider(color = AxiomLine)
                SettingToggle(
                    icon = { Icon(Icons.Filled.Settings, null, tint = AxiomGreenDark) },
                    title = tr(lang, "Плавные анимации", "Motion and animations", "动态与动画"),
                    description = tr(lang, "Персонажи, переходы и эффекты наград", "Characters, transitions and reward effects", "角色、页面过渡与奖励效果"),
                    checked = settings.animationsEnabled,
                    onCheckedChange = { onSettingsChange(settings.copy(animationsEnabled = it)) }
                )
            }
        }
        item {
            SettingsSection(
                title = tr(lang, "Звук и отклик", "Sound & feedback", "声音与反馈"),
                subtitle = tr(lang, "Небольшие сигналы во время занятий", "Small cues while you learn", "学习过程中的轻提示")
            ) {
                SettingToggle(
                    icon = { Icon(Icons.Filled.VolumeUp, null, tint = AxiomBlue) },
                    title = tr(lang, "Звуковые сигналы", "Sound effects", "音效"),
                    description = tr(lang, "Звук правильного и неправильного ответа", "Correct and incorrect answer cues", "答对和答错时播放提示音"),
                    checked = settings.soundEnabled,
                    onCheckedChange = { onSettingsChange(settings.copy(soundEnabled = it)) }
                )
                Divider(color = AxiomLine)
                SettingToggle(
                    icon = { Icon(Icons.Filled.Vibration, null, tint = AxiomOrange) },
                    title = tr(lang, "Виброотклик", "Haptic feedback", "触觉反馈"),
                    description = tr(lang, "Лёгкая вибрация при проверке ответа", "A light vibration when an answer is checked", "检查答案时轻微振动"),
                    checked = settings.hapticsEnabled,
                    onCheckedChange = { onSettingsChange(settings.copy(hapticsEnabled = it)) }
                )
            }
        }
        item {
            SettingsSection(
                title = tr(lang, "Учебная цель", "Daily study goal", "每日学习目标"),
                subtitle = tr(lang, "Сколько завершённых уроков хочешь сделать за день", "Choose how many lessons you want to finish each day", "设置每天希望完成的课程数")
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 3, 5).forEach { goal ->
                        Surface(
                            modifier = Modifier.weight(1f).clickable { onSettingsChange(settings.copy(dailyGoal = goal)) },
                            shape = RoundedCornerShape(13.dp),
                            color = if (settings.dailyGoal == goal) AxiomGreen.copy(alpha = .14f) else AxiomCanvas,
                            border = if (settings.dailyGoal == goal) BorderStroke(1.dp, AxiomGreen) else null
                        ) {
                            Column(Modifier.padding(vertical = 11.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(goal.toString(), color = if (settings.dailyGoal == goal) AxiomGreenDark else AxiomInk, fontWeight = FontWeight.Black, fontSize = 17.sp)
                                Text(tr(lang, "уроков", "lessons", "节课"), color = AxiomMuted, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            SettingsSection(
                title = tr(lang, "Напоминания", "Reminders", "提醒"),
                subtitle = tr(lang, "Мягкое напоминание о ежедневной практике", "A gentle reminder to practise each day", "每日学习的温和提醒")
            ) {
                SettingToggle(
                    icon = { Icon(Icons.Filled.NotificationsActive, null, tint = AxiomOrange) },
                    title = tr(lang, "Ежедневное напоминание", "Daily reminder", "每日提醒"),
                    description = tr(lang, "Показывать уведомление на этом устройстве", "Show a notification on this device", "在此设备上显示通知"),
                    checked = settings.dailyReminderEnabled,
                    onCheckedChange = { onSettingsChange(settings.copy(dailyReminderEnabled = it)) }
                )
                Divider(color = AxiomLine)
                Row(
                    Modifier.fillMaxWidth().clickable(enabled = settings.dailyReminderEnabled, onClick = onReminderTime).padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Schedule, null, tint = if (settings.dailyReminderEnabled) AxiomBlue else AxiomMuted)
                    Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tr(lang, "Время уведомления", "Reminder time", "提醒时间"), color = AxiomInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "%02d:%02d".format(settings.reminderHour, settings.reminderMinute),
                            color = AxiomMuted, fontSize = 11.sp
                        )
                    }
                    Text(tr(lang, "Изменить", "Change", "更改"), color = if (settings.dailyReminderEnabled) AxiomBlue else AxiomMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            SettingsSection(
                title = tr(lang, "Данные", "Data", "数据"),
                subtitle = tr(lang, "Управление локальным прогрессом", "Manage local learning progress", "管理本地学习进度")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.DeleteOutline, null, tint = Color(0xFFE05A55))
                    Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tr(lang, "Сбросить прогресс", "Reset progress", "重置学习进度"), color = AxiomInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(tr(lang, "Удалит XP, уроки и историю повторений", "Removes XP, lessons and review history", "删除经验值、课程和复习记录"), color = AxiomMuted, fontSize = 10.sp)
                    }
                    TextButton(onClick = { showResetConfirm = true }) {
                        Text(tr(lang, "Сбросить", "Reset", "重置"), color = Color(0xFFE05A55), fontSize = 10.sp)
                    }
                }
            }
        }
        item {
            Text(
                tr(lang, "Axiom хранит учебный прогресс локально в гостевом режиме. Для синхронизации между устройствами войди в аккаунт; доступность зависит от конфигурации Firebase.", "Axiom stores guest progress on this device. Sign in to sync across devices; availability depends on Firebase configuration.", "访客进度保存在本设备。登录后可跨设备同步，具体取决于 Firebase 配置。"),
                color = AxiomMuted, fontSize = 10.sp, lineHeight = 15.sp
            )
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(tr(lang, "Сбросить прогресс?", "Reset progress?", "重置学习进度？")) },
            text = { Text(tr(lang, "Это действие удалит накопленный опыт, завершённые уроки и историю повторений на этом устройстве. Аккаунт не будет удалён.", "This removes XP, completed lessons and review history from this device. Your account will not be deleted.", "这会删除本设备上的经验值、已完成课程和复习记录，不会删除账户。")) },
            confirmButton = {
                Button(onClick = { showResetConfirm = false; onResetData() }) {
                    Text(tr(lang, "Удалить прогресс", "Reset progress", "重置进度"))
                }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text(tr(lang, "Отмена", "Cancel", "取消")) } }
        )
    }
}

@Composable
private fun SettingsSection(title: String, subtitle: String, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = currentPalette.surface),
        shape = RoundedCornerShape(21.dp),
        border = BorderStroke(1.dp, AxiomLine)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = AxiomInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, color = AxiomMuted, fontSize = 10.sp)
            }
            content()
        }
    }
}

@Composable
private fun SettingToggle(
    icon: @Composable () -> Unit,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = RoundedCornerShape(12.dp), color = AxiomCanvas, modifier = Modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) { icon() }
        }
        Column(Modifier.weight(1f).padding(start = 11.dp, end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = AxiomInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(description, color = AxiomMuted, fontSize = 10.sp, lineHeight = 14.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

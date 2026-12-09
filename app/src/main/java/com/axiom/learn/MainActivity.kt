package com.axiom.learn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.launch

private val ComponentActivity.store by preferencesDataStore(name="axiom")
private val XP=intPreferencesKey("xp")
private val DONE=intPreferencesKey("done")
private enum class Lang { RU, EN, ZH }
private val green=Color(0xFF58CC02)
private val ink=Color(0xFF263238)
private val muted=Color(0xFF718096)
private val bg=Color(0xFFF7F9FC)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  setContent {
   val scope= rememberCoroutineScope()
   var lang by remember { mutableStateOf(Lang.RU) }
   var xp by remember { mutableIntStateOf(0) }
   var done by remember { mutableIntStateOf(0) }
   var lesson by remember { mutableStateOf(false) }
   var answer by remember { mutableIntStateOf(-1) }
   var checked by remember { mutableStateOf(false) }
   LaunchedEffect(Unit){store.data.collect{xp=it[XP]?:0;done=it[DONE]?:0}}
   MaterialTheme(colorScheme=lightColorScheme(primary=green,background=bg,surface=Color.White,onSurface=ink)){
    Surface(Modifier.fillMaxSize(),color=bg){
     if(lesson) {
      Column(Modifier.fillMaxSize().padding(22.dp),verticalArrangement=Arrangement.spacedBy(20.dp)){
       Text("✕                                      ❤️ 5",fontSize=18.sp,modifier=Modifier.clickable{lesson=false})
       Text(if(lang==Lang.RU)"Первые шаги" else if(lang==Lang.EN)"First steps" else "第一步",color=green,fontWeight=FontWeight.Bold)
       Text(if(lang==Lang.RU)"Сколько будет 7 + 5?" else if(lang==Lang.EN)"What is 7 + 5?" else "7 + 5 等于多少？",fontSize=28.sp,fontWeight=FontWeight.ExtraBold)
       listOf("10","12","13","14").forEachIndexed{i,v->
        Card(Modifier.fillMaxWidth().clickable{if(!checked)answer=i},colors=CardDefaults.cardColors(containerColor=if(answer==i)Color(0xFFEAF8FF) else Color.White),shape=RoundedCornerShape(15.dp)){Text(v,Modifier.padding(20.dp),fontSize=20.sp,fontWeight=FontWeight.Bold)}
       }
       if(checked)Text(if(answer==1)"✓ "+(if(lang==Lang.RU)"Верно! +10 XP" else if(lang==Lang.EN)"Correct! +10 XP" else "答对了！+10经验值") else if(lang==Lang.RU)"Попробуй ещё раз" else if(lang==Lang.EN)"Try again" else "再试一次",color=green,fontWeight=FontWeight.Bold)
       Spacer(Modifier.weight(1f))
       Button(onClick={if(checked){if(answer==1)scope.launch{store.edit{it[XP]=(it[XP]?:0)+10;it[DONE]=(it[DONE]?:0)+1}};lesson=false;answer=-1;checked=false}else checked=true},enabled=answer>=0||checked,modifier=Modifier.fillMaxWidth().height(55.dp)){Text(if(checked)"OK" else if(lang==Lang.ZH)"检查" else if(lang==Lang.EN)"Check" else "Проверить")}
      }
     } else {
      LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(18.dp)){
       item{Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("AXIOM",color=green,fontSize=28.sp,fontWeight=FontWeight.Black);Text(if(lang==Lang.RU)"Учись. Играй. Открывай новое." else if(lang==Lang.EN)"Learn. Play. Discover." else "学习 · 游戏 · 探索",color=muted)};Row{listOf(Lang.RU to "RU",Lang.EN to "EN",Lang.ZH to "中").forEach{(l,s)->Text(s,Modifier.clickable{lang=l}.padding(7.dp),color=if(lang==l)green else muted,fontWeight=FontWeight.Bold)}}}}
       item{Text("❤️ 5          ⚡ $xp XP          🔥 0",Modifier.fillMaxWidth().padding(15.dp),fontWeight=FontWeight.Bold)}
       item{Card(colors=CardDefaults.cardColors(containerColor=Color(0xFFEAF8FF))){Column(Modifier.padding(18.dp)){Text(if(lang==Lang.RU)"ЦЕЛЬ ДНЯ" else if(lang==Lang.EN)"DAILY GOAL" else "每日目标",color=Color(0xFF1CB0F6),fontWeight=FontWeight.Bold);Text(if(lang==Lang.RU)"Каждый день становись сильнее" else if(lang==Lang.EN)"A little progress every day" else "每天进步一点点",fontSize=20.sp);LinearProgressIndicator(progress={done.coerceAtMost(3)/3f},Modifier.fillMaxWidth().padding(top=10.dp))}}
       item{Text(if(lang==Lang.RU)"ТВОЙ ПУТЬ" else if(lang==Lang.EN)"YOUR PATH" else "你的学习路径",color=muted,fontWeight=FontWeight.Bold);Text(if(lang==Lang.RU)"1 класс" else if(lang==Lang.EN)"Grade 1" else "一年级",fontSize=26.sp,fontWeight=FontWeight.ExtraBold)}
       item{Card(onClick={lesson=true},shape=RoundedCornerShape(20.dp)){Row(Modifier.fillMaxWidth().padding(18.dp),verticalAlignment=Alignment.CenterVertically){Text("➕",fontSize=28.sp);Spacer(Modifier.width(15.dp));Column(Modifier.weight(1f)){Text(if(lang==Lang.RU)"Математика" else if(lang==Lang.EN)"Mathematics" else "数学",fontSize=19.sp,fontWeight=FontWeight.Bold);Text(if(lang==Lang.RU)"Числа вокруг нас" else if(lang==Lang.EN)"Numbers around us" else "身边的数字",color=muted)};Text("›",fontSize=28.sp,color=green)}}}
       item{Card(shape=RoundedCornerShape(20.dp)){Row(Modifier.fillMaxWidth().padding(18.dp),verticalAlignment=Alignment.CenterVertically){Text("⚛️",fontSize=28.sp);Spacer(Modifier.width(15.dp));Column{Text(if(lang==Lang.RU)"Физика" else if(lang==Lang.EN)"Physics" else "物理",fontSize=19.sp,fontWeight=FontWeight.Bold);Text(if(lang==Lang.RU)"Движение и энергия" else if(lang==Lang.EN)"Motion and energy" else "运动与能量",color=muted)}}}}
       item{Text(if(lang==Lang.RU)"Пройдено уроков: $done" else if(lang==Lang.EN)"Lessons completed: $done" else "已完成课程：$done",color=muted)}
      }
     }
    }
   }
  }
 }
}

package com.vayzu.school

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity:Activity(){
 private val bg=Color.rgb(8,15,31);private val panel=Color.rgb(13,27,49);private val cyan=Color.rgb(39,190,239);private var root:LinearLayout?=null
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=bg;window.navigationBarColor=bg;render();TickReceiver.schedule(this)}
 private fun text(s:String,size:Float,color:Int=Color.WHITE,bold:Boolean=false):TextView=TextView(this).apply{text=s;textSize=size;setTextColor(color);if(bold)setTypeface(null,1);setPadding(0,6,0,6)}
 private fun button(s:String,action:()->Unit):Button=Button(this).apply{text=s;setTextColor(Color.WHITE);setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(19,67,100)));setOnClickListener{action()}}
 private fun render(){val ru=ScheduleStore.lang(this)=="ru";val box=LinearLayout(this).apply{orientation=1;setPadding(20,22,20,20);setBackgroundColor(bg)};root=box
 box.addView(text("VAYZU SCHOOL",26f,cyan,true));box.addView(text(if(ru)"ТВОЁ РАСПИСАНИЕ • УМНЫЙ ВИДЖЕТ" else "ТВІЙ РОЗКЛАД • РОЗУМНИЙ ВІДЖЕТ",12f,Color.LTGRAY,true))
 val state=ScheduleStore.state(this);val card=LinearLayout(this).apply{orientation=1;setPadding(16,16,16,16);setBackgroundColor(panel)};box.addView(card,LinearLayout.LayoutParams(-1,-2).apply{topMargin=18});card.addView(text(state.first,17f,cyan,true));card.addView(text((if(ru)"До следующего урока: " else "До наступного уроку: ")+state.second,16f,Color.WHITE,true));val next=state.third;card.addView(text(next?.subject?:if(ru)"Нет ближайшего урока" else "Немає найближчого уроку",25f,Color.WHITE,true));card.addView(text(next?.let{"${it.start}–${it.end} • ${if(ru)"Кабинет" else "Кабінет"} ${it.room}"}?:"",14f,cyan))
 box.addView(button(if(ru)"📅  Расписание уроков" else "📅  Розклад уроків"){showSchedule()}.apply{layoutParams=LinearLayout.LayoutParams(-1,-2).apply{topMargin=18}})
 box.addView(button(if(ru)"🌐  Язык: Русский / Українська" else "🌐  Мова: Українська / Русский"){ScheduleStore.setLang(this,if(ru)"uk" else "ru");render()})
 box.addView(button(if(ru)"🎨  Сменить персонажа" else "🎨  Змінити персонажа"){ScheduleStore.nextCharacter(this);SchoolWidget().refresh(this);render()})
 box.addView(button(if(ru)"＋  Добавить урок" else "＋  Додати урок"){editLesson(null)})
 box.addView(text(if(ru)"Нажми «Расписание», чтобы изменить уроки. Виджет обновляется автоматически примерно раз в минуту." else "Натисни «Розклад», щоб змінити уроки. Віджет оновлюється автоматично приблизно щохвилини.",12f,Color.LTGRAY))
 setContentView(ScrollView(this).apply{addView(box)})
 }
 private fun showSchedule(){val ru=ScheduleStore.lang(this)=="ru";val list=ScheduleStore.load(this).sortedWith(compareBy<Lesson>{it.day}.thenBy{it.start});val labels=list.map{"${ScheduleStore.dayName(it.day,ru)} • ${it.start}–${it.end}
${it.subject} • ${if(ru)"каб." else "каб."}${it.room}"}.toTypedArray();AlertDialog.Builder(this).setTitle(if(ru)"Расписание уроков" else "Розклад уроків").setItems(labels){_,i->editLesson(list[i])}.setPositiveButton(if(ru)"Добавить" else "Додати"){_,_->editLesson(null)}.setNegativeButton(if(ru)"Закрыть" else "Закрити",null).show()}
 private fun editLesson(old:Lesson?){val ru=ScheduleStore.lang(this)=="ru";val form=LinearLayout(this).apply{orientation=1;setPadding(22,8,22,0)};val day=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,(1..5).map{ScheduleStore.dayName(it,ru)});setSelection(((old?.day?:1)-1).coerceIn(0,4))};fun field(h:String,v:String)=EditText(this).apply{hint=h;setSingleLine();setText(v);setTextColor(Color.WHITE);setHintTextColor(Color.LTGRAY)};val start=field("08:00",old?.start?:"08:00");val end=field("08:40",old?.end?:"08:40");val subject=field(if(ru)"Название предмета" else "Назва предмета",old?.subject?:"");val room=field(if(ru)"Кабинет" else "Кабінет",old?.room?:"");form.addView(day);listOf(start,end,subject,room).forEach{form.addView(it)};val dlg=AlertDialog.Builder(this).setTitle(if(ru)"Урок" else "Урок").setView(form).setPositiveButton(if(ru)"Сохранить" else "Зберегти"){_,_->try{val a=ScheduleStore.load(this);if(old!=null)a.remove(old);a.add(Lesson(day.selectedItemPosition+1,start.text.toString(),end.text.toString(),subject.text.toString(),room.text.toString().ifBlank{"—"}));ScheduleStore.save(this,a);SchoolWidget().refresh(this);render()}catch(_:Exception){Toast.makeText(this,"Проверь время в формате 08:00",Toast.LENGTH_LONG).show()}}.setNegativeButton(if(ru)"Отмена" else "Скасувати",null);if(old!=null)dlg.setNeutralButton(if(ru)"Удалить" else "Видалити"){_,_->val a=ScheduleStore.load(this);a.remove(old);ScheduleStore.save(this,a);SchoolWidget().refresh(this);render()};dlg.show()}
}

package com.vayzu.school

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.*
import java.time.format.DateTimeFormatter

data class Lesson(val day:Int,val start:String,val end:String,val subject:String,val room:String="—")
object ScheduleStore {
    private const val PREF="vayzu_school"
    fun lang(c:Context)=c.getSharedPreferences(PREF,0).getString("lang","ru")?:"ru"
    fun setLang(c:Context,v:String){c.getSharedPreferences(PREF,0).edit().putString("lang",v).apply()}
    fun characters(c:Context)=c.getSharedPreferences(PREF,0).getInt("character",0)
    fun nextCharacter(c:Context){c.getSharedPreferences(PREF,0).edit().putInt("character",(characters(c)+1)%5).apply()}
    fun load(c:Context):MutableList<Lesson>{
        val p=c.getSharedPreferences(PREF,0); val raw=p.getString("lessons",null)
        if(raw==null){ val seed= mutableListOf(
            Lesson(1,"09:00","09:45","Мистецтво / Искусство","—"),Lesson(1,"09:50","10:35","Мистецтво / Искусство","—"),Lesson(1,"10:50","11:35","Информатика","—"),Lesson(1,"11:50","12:35","Физика","—"),Lesson(1,"12:50","13:35","Украинский язык","—"),Lesson(5,"11:50","12:35","Физкультура","—"))
            save(c,seed); return seed
        }
        val a=JSONArray(raw); return MutableList(a.length()){i->val o=a.getJSONObject(i);Lesson(o.getInt("d"),o.getString("s"),o.getString("e"),o.getString("n"),o.optString("r","—"))}
    }
    fun save(c:Context,list:List<Lesson>){val a=JSONArray();list.forEach{a.put(JSONObject().put("d",it.day).put("s",it.start).put("e",it.end).put("n",it.subject).put("r",it.room))};c.getSharedPreferences(PREF,0).edit().putString("lessons",a.toString()).apply()}
    fun state(c:Context):Triple<String,String,Lesson?>{
        val now=LocalDateTime.now();val today=now.dayOfWeek.value;val all=load(c).sortedBy{it.start};
        val current=all.firstOrNull{it.day==today && now.toLocalTime()>=LocalTime.parse(it.start)&&now.toLocalTime()<LocalTime.parse(it.end)}
        if(current!=null){val left=Duration.between(now,LocalDateTime.of(now.toLocalDate(),LocalTime.parse(current.end))).seconds;return Triple(if(lang(c)=="ru")"ИДЁТ УРОК" else "ТРИВАЄ УРОК",fmt(left),current)}
        val next=all.filter{it.day>today || (it.day==today&&LocalTime.parse(it.start)>now.toLocalTime())}.minWithOrNull(compareBy<Lesson>{it.day}.thenBy{it.start})
        if(next==null)return Triple(if(lang(c)=="ru")"УРОКИ ЗАКОНЧИЛИСЬ" else "УРОКИ ЗАКІНЧИЛИСЯ","—",null)
        val days=(next.day-today+7)%7;val date=now.toLocalDate().plusDays(days.toLong());val target=LocalDateTime.of(date,LocalTime.parse(next.start));return Triple(if(lang(c)=="ru")"УРОКИ ЗАКОНЧИЛИСЬ" else "УРОКИ ЗАКІНЧИЛИСЯ",fmt(Duration.between(now,target).seconds),next)
    }
    private fun fmt(s:Long):String{val x=s.coerceAtLeast(0);return "%02d:%02d:%02d".format(x/3600,(x%3600)/60,x%60)}
    fun dayName(day:Int,ru:Boolean)=if(ru) listOf("","Понедельник","Вторник","Среда","Четверг","Пятница","Суббота","Воскресенье")[day] else listOf("","Понеділок","Вівторок","Середа","Четвер","П’ятниця","Субота","Неділя")[day]
}

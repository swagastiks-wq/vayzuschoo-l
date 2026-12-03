package com.vayzu.school

import android.app.*
import android.appwidget.AppWidgetManager
import android.content.*
import android.widget.RemoteViews
import java.time.LocalDateTime

class SchoolWidget:AppWidgetProvider(){
 override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray){ids.forEach{update(c,m,it)};TickReceiver.schedule(c)}
 companion object { fun update(c:Context,m:AppWidgetManager,id:Int){val v=RemoteViews(c.packageName,R.layout.widget_school);val (status,count,lesson)=ScheduleStore.state(c);val ru=ScheduleStore.lang(c)=="ru";v.setTextViewText(R.id.status,status);v.setTextViewText(R.id.countdown,(if(ru)"До следующего урока " else "До наступного уроку ")+count);v.setTextViewText(R.id.lesson_meta,lesson?.let{(if(ru)"СЛЕДУЮЩИЙ УРОК · " else "НАСТУПНИЙ УРОК · ")+it.start+"–"+it.end}?:if(ru)"РАСПИСАНИЕ НЕ ЗАПОЛНЕНО" else "РОЗКЛАД НЕ ЗАПОВНЕНО");v.setTextViewText(R.id.subject,lesson?.subject?:if(ru)"Уроки закончились" else "Уроки закінчилися");v.setTextViewText(R.id.room,(if(ru)"Кабинет " else "Кабінет ")+(lesson?.room?:"—"));val chars=listOf(R.drawable.character_1,R.drawable.character_2,R.drawable.character_3,R.drawable.character_4,R.drawable.character_5);v.setImageViewResource(R.id.character,chars[ScheduleStore.characters(c)]);val i=Intent(c,MainActivity::class.java);val pi=PendingIntent.getActivity(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE);v.setOnClickPendingIntent(R.id.subject,pi);m.updateAppWidget(id,v)}
 fun refresh(c:Context){val m=AppWidgetManager.getInstance(c);val ids=m.getAppWidgetIds(ComponentName(c,SchoolWidget::class.java));ids.forEach{update(c,m,it)}} }
}
class TickReceiver:BroadcastReceiver(){override fun onReceive(c:Context,i:Intent?){SchoolWidget().refresh(c);schedule(c)} companion object{fun schedule(c:Context){val am=c.getSystemService(Context.ALARM_SERVICE) as AlarmManager;val i=PendingIntent.getBroadcast(c,99,Intent(c,TickReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE);am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,System.currentTimeMillis()+60_000,i)}}}
class BootReceiver:BroadcastReceiver(){override fun onReceive(c:Context,i:Intent?){SchoolWidget().refresh(c);TickReceiver.schedule(c)}}

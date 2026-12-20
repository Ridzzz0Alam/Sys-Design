package com.sysdesign.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.sysdesign.app.MainActivity
import com.sysdesign.app.R
import com.sysdesign.app.container
import com.sysdesign.app.domain.stats

class StreakWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val stats = context.container.store.state.value.stats()
        provideContent {
            WidgetBody(streak = stats.streak, done = stats.answeredToday, level = stats.level)
        }
    }

    companion object {
        suspend fun refresh(context: Context) = StreakWidget().updateAll(context)
    }
}

@Composable
private fun WidgetBody(streak: Int, done: Boolean, level: Int) {
    val white = ColorProvider(Color(0xFFF4F7FB))
    val muted = ColorProvider(Color(0xFF8FA3C0))
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFF0B1426))
            .cornerRadius(20.dp)
            .padding(12.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(R.drawable.ic_flame), contentDescription = null, modifier = GlanceModifier.size(26.dp))
            Spacer(GlanceModifier.width(6.dp))
            Text("$streak", style = TextStyle(color = white, fontSize = 24.sp, fontWeight = FontWeight.Bold))
            Spacer(GlanceModifier.width(4.dp))
            Text("day streak", style = TextStyle(color = muted, fontSize = 12.sp))
        }
        Text(
            if (done) "✓ Today's question done · Lv $level" else "Today's question is waiting",
            style = TextStyle(color = ColorProvider(if (done) Color(0xFF2EC5D3) else Color(0xFFFF9F43)), fontSize = 12.sp),
        )
    }
}

class StreakWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StreakWidget()
}

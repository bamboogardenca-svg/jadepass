package app.jadepass.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import app.jadepass.MainActivity
import app.jadepass.R
import app.jadepass.data.ThemeMode
import app.jadepass.data.readThemeHint
import java.util.Calendar

/**
 * Lightweight Wave 6 Home-Screen Widget ("Shared Word of the Day").
 * - Uses RemoteViews (< 1 MB Binder safe, zero Glance/Compose bloat)
 * - API 34–36 safe explicit PendingIntent with FLAG_IMMUTABLE
 * - Daily deterministic rotation across curated dual-track cognates/splits
 * - Follows the in-app theme (dark Night Market default, Paper Tea light layout);
 *   the picker preview uses the dark default layout.
 */
class WordOfTheDayWidget : AppWidgetProvider() {

    private data class DailyWord(
        val canto: String,
        val jyutping: String,
        val mando: String,
        val pinyin: String,
        val gloss: String
    )

    private val words = listOf(
        DailyWord("凍檸茶", "dung3 ling4 caa4", "冰柠檬茶", "bīng níngméngchá", "Iced lemon tea"),
        DailyWord("走冰", "zau2 bing1", "去冰", "qùbīng", "No ice / hold the ice"),
        DailyWord("唔該", "m4 goi1", "麻烦你 / 谢谢", "máfan nǐ / xièxie", "Excuse me / thanks (service)"),
        DailyWord("多謝", "do1 ze6", "谢谢", "xièxie", "Thanks (gifts & treats)"),
        DailyWord("埋單", "maai4 daan1", "买单 / 结账", "mǎidān / jiézhàng", "Check please"),
        DailyWord("細份", "sai3 fan6", "小份", "xiǎofèn", "Small portion"),
        DailyWord("平啲", "peng4 di1", "便宜一点", "piányi yìdiǎn", "A bit cheaper")
    )

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    private fun updateWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val item = words[dayOfYear % words.size]
        val layoutRes = if (readThemeHint(context) == ThemeMode.PAPER_TEA) {
            R.layout.widget_word_of_day_light
        } else {
            R.layout.widget_word_of_day
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        for (widgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, layoutRes).apply {
                setTextViewText(R.id.widget_canto, "${item.canto}  ${item.jyutping}")
                setTextViewText(R.id.widget_mando, "${item.mando}  ${item.pinyin}")
                setTextViewText(R.id.widget_gloss, item.gloss)
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    companion object {
        /** Re-renders every placed widget (e.g. after an in-app theme change). */
        fun refreshAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val widgetIds = manager.getAppWidgetIds(ComponentName(appContext, WordOfTheDayWidget::class.java))
            if (widgetIds.isNotEmpty()) {
                WordOfTheDayWidget().updateWidgets(appContext, manager, widgetIds)
            }
        }
    }
}

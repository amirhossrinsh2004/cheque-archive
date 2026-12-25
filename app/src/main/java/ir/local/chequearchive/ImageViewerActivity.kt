package ir.local.chequearchive

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.*
import android.graphics.BitmapFactory
import java.io.File

class ImageViewerActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState)
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(16,12,16,12); layoutDirection=View.LAYOUT_DIRECTION_RTL }
        box.addView(TextView(this).apply { text="تصاویر چک ${intent.getStringExtra("number") ?: ""}"; textSize=22f; setPadding(0,8,0,12) })
        val scroll=ScrollView(this); val items=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        listOf("رو" to intent.getStringExtra("front"), "پشت" to intent.getStringExtra("back")).forEach { (label,path) ->
            items.addView(TextView(this).apply { text="سمت $label"; textSize=18f; setPadding(0,12,0,4) })
            val image=ImageView(this).apply { adjustViewBounds=true; scaleType=ImageView.ScaleType.FIT_CENTER }
            if(path!=null && File(path).exists()) image.setImageBitmap(BitmapFactory.decodeFile(path)) else image.setImageResource(android.R.drawable.ic_menu_report_image)
            items.addView(image,LinearLayout.LayoutParams(-1,320))
        }
        scroll.addView(items); box.addView(scroll,LinearLayout.LayoutParams(-1,0,1f)); box.addView(Button(this).apply { text="بستن"; setOnClickListener { finish() } }); setContentView(box)
    }
}

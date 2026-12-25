package ir.local.chequearchive

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.core.content.FileProvider
import java.io.File

class MainActivity : Activity() {
    private lateinit var db: ChequeDb
    private lateinit var number: EditText
    private lateinit var search: EditText
    private lateinit var status: TextView
    private lateinit var results: LinearLayout
    private var frontPath: String? = null
    private var backPath: String? = null
    private var pendingSide = "front"
    private val frontButton by lazy { button("📷 ثبت تصویر رو") { capture("front") } }
    private val backButton by lazy { button("📷 ثبت تصویر پشت") { capture("back") } }

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); db=ChequeDb(this); buildUi(); refresh("") }
    private fun buildUi() {
        val outer=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(20,20,20,12); layoutDirection=View.LAYOUT_DIRECTION_RTL }
        outer.addView(TextView(this).apply { text="بایگانی چک"; textSize=26f; gravity=Gravity.CENTER; setPadding(0,8,0,18) })
        number=EditText(this).apply { hint="شماره چک"; inputType=android.text.InputType.TYPE_CLASS_TEXT; textDirection=View.TEXT_DIRECTION_FIRST_STRONG }
        outer.addView(number)
        outer.addView(frontButton); outer.addView(backButton)
        status=TextView(this).apply { text="برای هر دو سمت، دوربین را باز کنید."; setPadding(4,8,4,8) }; outer.addView(status)
        outer.addView(button("ذخیره چک") { saveCheque() })
        outer.addView(TextView(this).apply { text="جست‌وجوی شماره چک"; textSize=18f; setPadding(0,20,0,4) })
        search=EditText(this).apply { hint="بخشی از شماره را بنویسید" }
        outer.addView(search)
        outer.addView(button("جست‌وجو") { refresh(search.text.toString().trim()) })
        results=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        val scroll=ScrollView(this); scroll.addView(results); outer.addView(scroll, LinearLayout.LayoutParams(-1,0,1f))
        setContentView(outer)
    }
    private fun button(label: String, action: () -> Unit)=Button(this).apply { text=label; setOnClickListener { action() } }
    private fun capture(side: String) {
        if (number.text.toString().trim().isEmpty()) { number.error="ابتدا شماره چک را وارد کنید"; return }
        pendingSide=side
        val dir=File(filesDir,"cheques").apply { mkdirs() }
        val file=File(dir,"${System.currentTimeMillis()}_${side}.jpg")
        val uri=FileProvider.getUriForFile(this,"$packageName.fileprovider",file)
        val intent=Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE).putExtra(android.provider.MediaStore.EXTRA_OUTPUT,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        try { startActivityForResult(intent,if(side=="front") 1 else 2); if(side=="front") frontPath=file.absolutePath else backPath=file.absolutePath }
        catch (e: Exception) { file.delete(); status.text="برنامه دوربین در دسترس نیست." }
    }
    @Deprecated("Camera intent result") override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) { super.onActivityResult(requestCode,resultCode,data); val path=if(requestCode==1) frontPath else if(requestCode==2) backPath else null
        if(requestCode in 1..2 && resultCode!=Activity.RESULT_OK) { path?.let { File(it).delete() }; if(requestCode==1) frontPath=null else backPath=null }
        status.text=if(frontPath!=null && backPath!=null) "هر دو تصویر آماده ذخیره‌اند." else "تصویر ثبت‌شده: ${if(requestCode==1) "رو" else "پشت"}."
    }
    private fun saveCheque() {
        val n=number.text.toString().trim()
        if(n.isEmpty()) { number.error="شماره چک الزامی است"; return }
        val f=frontPath; val b=backPath
        if(f==null || b==null || !File(f).exists() || !File(b).exists()) { status.text="لطفاً ابتدا عکس رو و پشت چک را ثبت کنید."; return }
        if(db.save(n,f,b)) { Toast.makeText(this,"چک ذخیره شد",Toast.LENGTH_SHORT).show(); number.text.clear(); frontPath=null; backPath=null; status.text="ذخیره شد؛ تاریخ و زمان خودکار ثبت شد."; refresh(search.text.toString().trim()) }
        else status.text="ذخیره انجام نشد. شماره چک را بررسی کنید."
    }
    private fun refresh(q:String) {
        if(!::results.isInitialized) return
        results.removeAllViews()
        db.search(q).forEach { c -> results.addView(button("چک ${c.number}  •  مشاهده تصاویر") { startActivity(Intent(this,ImageViewerActivity::class.java).putExtra("front",c.front).putExtra("back",c.back).putExtra("number",c.number)) }) }
        if(results.childCount==0) results.addView(TextView(this).apply { text="موردی پیدا نشد"; setPadding(8,12,8,12) })
    }
}

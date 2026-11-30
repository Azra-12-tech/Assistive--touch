package com.bro.assistive
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.*
import android.widget.*
import android.hardware.camera2.CameraManager
import android.app.ActivityManager
import android.os.BatteryManager
import android.content.Context
class FloatingService : Service() {
    private lateinit var windowManager: WindowManager
    private var floatBtn: View? = null
    private var menuView: View? = null
    private var isFlashOn = false
    private var isMenuOpen = false
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showFloatButton()
    }
    private fun showFloatButton() {
        val params = WindowManager.LayoutParams(150,150,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT)
        params.gravity = Gravity.TOP or Gravity.START; params.x = 100; params.y = 400
        val btn = Button(this).apply { text = "●"; textSize = 30f }
        var lastX=0; var lastY=0; var isMove=false
        btn.setOnTouchListener { _, event ->
            when(event.action){
                MotionEvent.ACTION_DOWN -> { lastX=event.rawX.toInt(); lastY=event.rawY.toInt(); isMove=false; true }
                MotionEvent.ACTION_MOVE -> { val dx=event.rawX.toInt()-lastX; val dy=event.rawY.toInt()-lastY; if(Math.abs(dx)>10||Math.abs(dy)>10) isMove=true; params.x+=dx; params.y+=dy; windowManager.updateViewLayout(btn,params); lastX=event.rawX.toInt(); lastY=event.rawY.toInt(); true }
                MotionEvent.ACTION_UP -> { if(!isMove) toggleMenu(); true }
                else -> false
            }
        }
        floatBtn = btn; windowManager.addView(btn, params)
    }
    private fun toggleMenu() {
        if(isMenuOpen){ hideMenu(); return }
        isMenuOpen = true
        val params = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT)
        params.gravity = Gravity.CENTER
        val layout = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(40,40,40,40); setBackgroundColor(0xFF222222.toInt()) }
        fun addBtn(title:String, action:()->Unit){ val b=Button(this).apply{ text=title }; b.setOnClickListener{ action() }; layout.addView(b) }
        addBtn("🔦 Flashlight"){ toggleFlash() }
        addBtn("🧠 Processor / Memory / Suhu"){ showInfo() }
        addBtn("📸 Screenshot"){ takeScreenshot() }
        addBtn("🧮 Calculator"){ Toast.makeText(this,"Calculator Bro! Coming!",Toast.LENGTH_SHORT).show() }
        addBtn("🪟 YouTube Melayang"){ openAppFloating("com.google.android.youtube") }
        addBtn("🪟 WA Melayang"){ openAppFloating("com.whatsapp") }
        addBtn("❌ Tutup"){ hideMenu() }
        menuView = layout; windowManager.addView(layout, params)
    }
    private fun hideMenu(){ menuView?.let{ windowManager.removeView(it) }; menuView=null; isMenuOpen=false }
    private fun toggleFlash(){
        val cam = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val id = cam.cameraIdList[0]; isFlashOn=!isFlashOn; cam.setTorchMode(id,isFlashOn)
        Toast.makeText(this,if(isFlashOn)"Senter ON Bro!" else "Senter OFF Bro!",Toast.LENGTH_SHORT).show()
    }
    private fun showInfo(){
        var cpu="CPU Android"
        try{ cpu = java.io.File("/proc/cpuinfo").readText().lines().firstOrNull{ it.contains("Hardware") } ?: "CPU Android" }catch(e:Exception){}
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mem = ActivityManager.MemoryInfo(); am.getMemoryInfo(mem)
        val totalGB = mem.totalMem/1024/1024/1024.0; val availGB = mem.availMem/1024/1024/1024.0
        val bm = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val temp = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_TEMPERATURE)/10.0
        Toast.makeText(this,"CPU: $cpu\nRAM: ${String.format("%.1f",totalGB-availGB)} / ${String.format("%.1f",totalGB)} GB\nSuhu: $temp°C",Toast.LENGTH_LONG).show()
    }
    private fun takeScreenshot(){ Toast.makeText(this,"Screenshot: Buka MainActivity Bro!",Toast.LENGTH_LONG).show() }
    private fun openAppFloating(pkg:String){
        hideMenu()
        try{
            val intent = packageManager.getLaunchIntentForPackage(pkg)
            intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
            val options = android.app.ActivityOptions.makeBasic()
            options.setLaunchWindowingMode(android.app.ActivityOptions.WINDOWING_MODE_FREEFORM)
            startActivity(intent, options.toBundle())
        }catch(e:Exception){ Toast.makeText(this,"App gak ketemu Bro!",Toast.LENGTH_SHORT).show() }
    }
    override fun onDestroy(){ super.onDestroy(); floatBtn?.let{ windowManager.removeView(it) } }
}

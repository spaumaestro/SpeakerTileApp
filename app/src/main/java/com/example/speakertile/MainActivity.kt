package com.example.speakertile
import android.app.Activity
import android.os.Bundle
import android.widget.*
import android.view.Gravity
class MainActivity:Activity(){
 override fun onCreate(s:Bundle?){
  super.onCreate(s)
  val l=LinearLayout(this).apply{ orientation=LinearLayout.VERTICAL; setPadding(48,96,48,48); gravity=Gravity.CENTER_HORIZONTAL }
  l.addView(TextView(this).apply{ text="Speaker Tile"; textSize=22f })
  l.addView(TextView(this).apply{ text="Pull down Quick Settings and add 'Speaker / Bluetooth' tile.\n\nTap tile: phone speaker <-> Bluetooth / wired.\nBluetooth stays connected. No background service."; setPadding(0,32,0,32) })
  val b=Button(this).apply{ text="Toggle speaker now"; setOnClickListener{ AudioSwitcher.toggle(this@MainActivity); Toast.makeText(this@MainActivity,"Speaker forced: ${AudioSwitcher.speakerForced}",Toast.LENGTH_SHORT).show() } }
  l.addView(b); setContentView(l)
 }
}

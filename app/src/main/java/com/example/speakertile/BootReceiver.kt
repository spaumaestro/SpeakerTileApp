package com.example.speakertile
import android.content.*
class BootReceiver:BroadcastReceiver(){ override fun onReceive(c:Context,i:Intent){ AudioSwitcher.speakerForced=false } }

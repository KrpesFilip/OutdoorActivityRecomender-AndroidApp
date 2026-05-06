package com.example.idealibrary

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.Marker
import android.app.Activity

class CustomInfoWindowAdapter(private val mContext : Context):GoogleMap.InfoWindowAdapter {

    private val mWindow : View = LayoutInflater.from(mContext).inflate(R.layout.custominfo_window, null)

    private fun renderWindowText( marker : Marker, view : View){
        var title  = marker.title
        var tvTitle : TextView = view.findViewById(R.id.infotitle)
        if(title!="")
        {
            tvTitle.setText(title)
        }

        var snippet  = marker.snippet
        var tvSnippet : TextView = view.findViewById(R.id.infobody)
        if(snippet!="")
        {
            tvSnippet.setText(snippet)
        }

    }

    override fun getInfoContents(marker: Marker): View? {
        renderWindowText(marker, mWindow)




        return mWindow
    }

    override fun getInfoWindow(marker: Marker): View? {
        renderWindowText(marker, mWindow)
        return mWindow
    }
}
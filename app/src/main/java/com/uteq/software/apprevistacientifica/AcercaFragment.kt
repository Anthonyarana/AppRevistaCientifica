package com.uteq.software.apprevistacientifica

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment

class AcercaFragment : Fragment(R.layout.fragment_acerca) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()
        val version = ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName
        view.findViewById<TextView>(R.id.version).text = "Versión $version"
    }
}

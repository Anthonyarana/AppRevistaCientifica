package com.uteq.software.apprevistacientifica

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.uteq.software.apprevistacientifica.utils.Enlaces

/** Muestra la versión HTML de un artículo, solo si el enlace es de revistas.uteq.edu.ec. */
class HtmlFragment : Fragment() {

    private var web: WebView? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = WebView(requireContext()).also { web = it }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val url = requireArguments().getString("url").orEmpty()
        if (!Enlaces.seguro(url)) {
            findNavController().popBackStack()
            return
        }

        val w = view as WebView
        w.settings.javaScriptEnabled = false
        w.settings.allowFileAccess = false
        w.settings.allowContentAccess = false
        w.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ) = !Enlaces.seguro(request.url.toString())
        }
        w.loadUrl(url)
    }

    override fun onDestroyView() {
        web?.apply { stopLoading(); destroy() }
        web = null
        super.onDestroyView()
    }
}

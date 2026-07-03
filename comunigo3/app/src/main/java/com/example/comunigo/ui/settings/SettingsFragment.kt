package com.example.comunigo.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioGroup
import android.widget.EditText
import android.widget.Button
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import com.example.comunigo3.R
import com.example.comunigo.utils.ThemeManager
import com.example.comunigo.ui.debug.DebugFragment

class SettingsFragment : Fragment() {

    private lateinit var themeManager: ThemeManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        themeManager = ThemeManager(requireContext())

        val rgThemes = view.findViewById<RadioGroup>(R.id.rgThemes)
        
        when (themeManager.getTheme()) {
            ThemeManager.THEME_LIGHT -> rgThemes.check(R.id.rbLight)
            ThemeManager.THEME_DARK -> rgThemes.check(R.id.rbDark)
            ThemeManager.THEME_CUSTOM -> rgThemes.check(R.id.rbCustom)
        }

        rgThemes.setOnCheckedChangeListener { _, checkedId ->
            val selectedTheme = when (checkedId) {
                R.id.rbLight -> ThemeManager.THEME_LIGHT
                R.id.rbDark -> ThemeManager.THEME_DARK
                R.id.rbCustom -> ThemeManager.THEME_CUSTOM
                else -> ThemeManager.THEME_LIGHT
            }
            
            themeManager.saveTheme(selectedTheme)
            ThemeManager.applyThemeSettings(selectedTheme)
            
            // Si es Custom, necesitamos recrear para forzar el Base Theme
            requireActivity().recreate()
        }

        val etSearchCode = view.findViewById<EditText>(R.id.etSearchCode)
        val btnLogs = view.findViewById<Button>(R.id.btnLogs)

        etSearchCode.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s?.toString()?.trim()?.equals("upn", ignoreCase = true) == true) {
                    btnLogs.visibility = View.VISIBLE
                } else {
                    btnLogs.visibility = View.GONE
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnLogs.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, DebugFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}

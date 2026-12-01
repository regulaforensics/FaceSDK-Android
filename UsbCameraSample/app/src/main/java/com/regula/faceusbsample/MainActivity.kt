package com.regula.faceusbsample

import android.os.Bundle
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.regula.faceusbsample.databinding.ActivityMainBinding
import com.regula.facesdk.enums.LivenessType

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: MainViewModel by lazy {
        ViewModelProvider(this, MainViewModelFactory())[MainViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdgeInsets()

        setupModeToggle()
        setupButtons()
        observeResults()

        viewModel.initFaceSdk(this)
    }

    private fun setupModeToggle() {
        binding.modeGroup.setOnCheckedChangeListener { _, checkedId ->
            setLivenessTypeEnabled(checkedId == R.id.modeLiveness)
        }
        setLivenessTypeEnabled(binding.modeLiveness.isChecked)
    }

    private fun setLivenessTypeEnabled(enabled: Boolean) {
        binding.livenessTypeTitle.isEnabled = enabled
        binding.livenessTypeGroup.isEnabled = enabled
        for (i in 0 until binding.livenessTypeGroup.childCount) {
            binding.livenessTypeGroup.getChildAt(i).isEnabled = enabled
        }
    }

    private fun setupButtons() {
        binding.nativeCameraButton.setOnClickListener {
            if (!applySettingsFromUi()) return@setOnClickListener
            clearResult()
            viewModel.start(this, isUsbCamera = false)
        }
        binding.usbCameraButton.setOnClickListener {
            if (!applySettingsFromUi()) return@setOnClickListener
            clearResult()
            viewModel.start(this, isUsbCamera = true)
        }
    }

    private fun applySettingsFromUi(): Boolean {
        val portrait = binding.orientationPortrait.isChecked
        val landscape = binding.orientationLandscape.isChecked
        if (!portrait && !landscape) {
            Toast.makeText(this, R.string.error_select_orientation, Toast.LENGTH_SHORT).show()
            return false
        }

        viewModel.isLivenessMode = binding.modeLiveness.isChecked
        viewModel.livenessType = when (binding.livenessTypeGroup.checkedRadioButtonId) {
            R.id.livenessPassive -> LivenessType.PASSIVE
            R.id.livenessPassiveBlink -> LivenessType.PASSIVE_WITH_BLINK
            else -> LivenessType.ACTIVE
        }
        viewModel.portrait = portrait
        viewModel.landscape = landscape
        viewModel.angle = when (binding.rotationGroup.checkedRadioButtonId) {
            R.id.rotation90 -> 90
            R.id.rotation180 -> 180
            R.id.rotation270 -> 270
            else -> 0
        }
        viewModel.flip = binding.flipCheckbox.isChecked
        return true
    }

    private fun observeResults() {
        viewModel.livenessSuccessCompletion.observe(this) { response ->
            response ?: return@observe
            response.exception?.let {
                binding.resultStatus.text = getString(R.string.result_error, it.message ?: "")
                binding.resultImage.setImageBitmap(null)
                return@observe
            }
            binding.resultStatus.text = getString(
                R.string.result_liveness_status,
                response.liveness?.name ?: "UNKNOWN"
            )
            binding.resultImage.setImageBitmap(response.bitmap)
        }

        viewModel.faceCaptureSuccessCompletion.observe(this) { response ->
            response ?: return@observe
            response.exception?.let {
                binding.resultStatus.text = getString(R.string.result_error, it.message ?: "")
                binding.resultImage.setImageBitmap(null)
                return@observe
            }
            binding.resultStatus.text = getString(R.string.result_face_capture_success)
            binding.resultImage.setImageBitmap(response.image?.bitmap)
        }
    }

    private fun clearResult() {
        binding.resultStatus.text = ""
        binding.resultImage.setImageBitmap(null)
    }

    private fun applyEdgeToEdgeInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
                        or WindowInsetsCompat.Type.displayCutout()
            )
            (view.layoutParams as? ViewGroup.MarginLayoutParams)?.also { params ->
                params.setMargins(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
                )
                view.layoutParams = params
            }
            insets
        }
    }
}

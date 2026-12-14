package com.example.agm.stepup

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import com.facesdk.facerecognitionsdk.kit.FaceEngine
import com.facesdk.facerecognitionsdk.kit.FaceGallery
import com.facesdk.facerecognitionsdk.kit.IdentifyOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface StepUp {
    object Idle : StepUp
    data class NeedFace(val why: List<String>) : StepUp
    object Checking : StepUp
    object Cleared : StepUp
    data class Blocked(val reason: String) : StepUp
}

class StepUpViewModel(app: Application) : AndroidViewModel(app) {
    private val gallery = FaceGallery.get(app)
    private val _state = MutableStateFlow<StepUp>(StepUp.Idle)
    val state: StateFlow<StepUp> = _state

    fun onEvent(event: Event) {
        val why = RiskRules.reasons(event)
        _state.value = if (why.isEmpty()) StepUp.Cleared else StepUp.NeedFace(why)
    }

    /** [signedInId] is the gallery id of the account that is signed in. */
    fun check(photo: Bitmap, signedInId: Long) {
        _state.value = StepUp.Checking
        FaceEngine.worker.execute {
            _state.value = when (val o = gallery.identify(photo, Policy.limits, livenessOn = true)) {
                is IdentifyOutcome.Rejected -> StepUp.Blocked(o.reason)
                is IdentifyOutcome.Done -> {
                    val best = o.result.primary?.best
                    when {
                        best == null || !Policy.limits.matches(best.similarity) -> StepUp.Blocked("no match")
                        best.id != signedInId -> StepUp.Blocked("face belongs to a different account")
                        else -> StepUp.Cleared
                    }
                }
            }
        }
    }
}

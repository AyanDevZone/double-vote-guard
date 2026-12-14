package com.example.agm.stepup

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val vm: StepUpViewModel by viewModels()
    private val status by lazy { label("Idle") }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(
            screen(
                label("AGM voting check"),
                button("Small action") { vm.onEvent(Event(amountCents = 1_200)) },
                button("Big action from a new device") { vm.onEvent(Event(amountCents = 90_000, newDevice = true)) },
                status,
            )
        )
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.state.collect { s ->
                    status.text = when (s) {
                        StepUp.Idle -> "Idle"
                        is StepUp.NeedFace -> "Face check needed: ${s.why.joinToString()}"
                        StepUp.Checking -> "Checking..."
                        StepUp.Cleared -> "Cleared"
                        is StepUp.Blocked -> "Blocked: ${s.reason}"
                    }
                }
            }
        }
    }
}

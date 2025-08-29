package com.example.intelligentgarage

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.intelligentgarage.databinding.ActivitySetBinding
import com.gyf.immersionbar.BarHide
import com.gyf.immersionbar.ImmersionBar

class SetActivity : AppCompatActivity() {
    private lateinit var binding:ActivitySetBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
    }

    private fun initView() {
        //设置共同沉浸式样式
        ImmersionBar.with(this).hideBar(BarHide.FLAG_HIDE_STATUS_BAR).init()
        binding.backBtn.setOnClickListener {
            finish()
        }
    }
}
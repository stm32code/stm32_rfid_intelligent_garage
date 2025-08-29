package com.example.intelligentgarage.DIYViews

import android.content.Context
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import com.example.intelligentgarage.Utils.HandlerAction
import com.example.intelligentgarage.databinding.UpdateAlertdialogViewBinding

class AlertDialogT(
    private val context: Context,
) : HandlerAction {
    private var builder = AlertDialog.Builder(context)
    private lateinit var alertDialog: AlertDialog
    private lateinit var binding: UpdateAlertdialogViewBinding


    /**
     *  显示
     */
    fun showDialog() {
        binding = UpdateAlertdialogViewBinding.inflate(LayoutInflater.from(context))
        builder.setTitle("添加日志").setView(binding.root)
        alertDialog = builder.create()
        binding.submitBtn.setOnClickListener {

        }
        alertDialog.show()
    }

    /**
     *
     */
    fun dismissDialog() {
        alertDialog.dismiss()
    }
}
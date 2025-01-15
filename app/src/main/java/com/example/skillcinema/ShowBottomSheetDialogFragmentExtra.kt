package com.example.skillcinema

import android.annotation.SuppressLint
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.skillcinema.bottomsheet.BottomSheetsAdapter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton


@SuppressLint("StaticFieldLeak")
private var currentBottomSheetDialog: BottomSheetDialog? = null

@SuppressLint("InflateParams")
fun Fragment.showBottomSheetError(errorsList: List<String>) {

    if (currentBottomSheetDialog != null) {
        val recyclerView =
            currentBottomSheetDialog!!.findViewById<RecyclerView>(R.id.bottom_sheets_dialog_message)

        val adapter = BottomSheetsAdapter()
        recyclerView?.adapter = adapter
        adapter.submitList(errorsList)

    } else {
        val bottomSheetDialogView = layoutInflater.inflate(R.layout.bottom_sheet_dialog, null)
        currentBottomSheetDialog = BottomSheetDialog(requireContext()).apply {
            setContentView(bottomSheetDialogView)
            findViewById<RecyclerView>(R.id.bottom_sheets_dialog_message)?.apply {
                adapter = BottomSheetsAdapter().also { adapter ->
                    adapter.submitList(errorsList)
                }
            }
            findViewById<MaterialButton>(R.id.close_button)?.setOnClickListener {
                dismiss()
                currentBottomSheetDialog = null
            }
            show()
        }
    }
}

package com.example.fuellog

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.fuellog.dialogs.AccessDialog
import com.example.fuellog.interfaces.AccessCanselListener
import com.example.fuellog.models.Transport
import com.example.fuellog.viewModels.AddEditTransportViewModel

class AddEditTransportActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NAME: String = "transport_id"
        const val RESULT_UPDATED: Int = -2
        const val RESULT_DELETE: Int = -3
    }

    private val TAG: String = "Test_code"

    lateinit var backBtn: ImageView
    lateinit var pageTitleTv: TextView
    lateinit var deleteIvBtn: ImageView
    lateinit var nameEt: EditText
    lateinit var companyEt: EditText
    lateinit var modelEt: EditText
    lateinit var yearEt: EditText
    lateinit var lengthEt: EditText
    lateinit var widthEt: EditText
    lateinit var heightEt: EditText
    lateinit var descriptionEt: EditText
    lateinit var addEditBtn: Button
    lateinit var deleteBtn: Button
    var transportId: String? = null
    var isUpdate: Boolean = false
    private var transport: Transport? = null

    lateinit var viewModel: AddEditTransportViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        setContentView(R.layout.activity_add_edit_transport)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }

        setReferences()
        setViewModel()

        transportId = intent.getStringExtra(EXTRA_NAME)
        Log.d(TAG, "onCreate: ExtraString value: $transportId")
        if (!transportId.equals("") && transportId != null) {
            setValuesToViews()
            isUpdate = true
        }

        backBtn.setOnClickListener { view ->
            setUnSuccessResult()
        }

        deleteIvBtn.setOnClickListener {
            openAccessDialog()
        }

        addEditBtn.setOnClickListener { view ->
            inputValidation()
        }

        deleteBtn.setOnClickListener { view ->
            openAccessDialog()
        }
    }

    fun setReferences() {
        backBtn = findViewById(R.id.back_btn)
        pageTitleTv = findViewById(R.id.page_title_tv)
        deleteIvBtn = findViewById(R.id.delete_iv_btn)
        nameEt = findViewById(R.id.name_et)
        companyEt = findViewById(R.id.company_et)
        modelEt = findViewById(R.id.model_et)
        yearEt = findViewById(R.id.year_et)
        lengthEt = findViewById(R.id.length_et)
        widthEt = findViewById(R.id.width_et)
        heightEt = findViewById(R.id.height_et)
        descriptionEt = findViewById(R.id.description_et)
        addEditBtn = findViewById(R.id.add_edit_btn)
        deleteBtn = findViewById(R.id.delete_btn)
    }

    fun setViewModel() {
        viewModel = ViewModelProvider(this).get(AddEditTransportViewModel::class.java)
        viewModel.initViewModel(baseContext)

        viewModel.isFocusNameEt().observe(this, Observer<Boolean> { item ->
            if (item) {
                nameEt.requestFocus()
            }
        })
        viewModel.isFocusCompanyEt().observe(this, Observer<Boolean> {
            if (it) {
                companyEt.requestFocus()
            }
        })
        viewModel.isFocusModelEt().observe(this, Observer<Boolean> {
            if (it) {
                modelEt.requestFocus()
            }
        })

        viewModel.isValidThisInput().observe(this, Observer<Boolean> {
            if (!it) {
                return@Observer
            }

            if (isUpdate) {
                updateTransport()
                return@Observer
            }

            addNewTransport()
        })

        viewModel.isAddedUpdatedThisNewTransport().observe(this, Observer<Boolean> { item ->
            if (!item) {
                Log.d(TAG, "New transport not added")
                return@Observer
            }

//            Log.d(TAG, "setViewModel: ADDED new transport")
            setSuccessResult()
        })

        viewModel.thisTransport().observe(this, Observer<Transport?> { item ->
            if (item == null) {
                Toast.makeText(baseContext, "Transport NOT Founded", Toast.LENGTH_SHORT).show()
                backPress()
                return@Observer
            }

            this.transport = item

            item.name?.let {
                nameEt.setText(it)
            }
            companyEt.setText(item.company ?: "")
            modelEt.setText(item.model ?: "")
            yearEt.setText(item.year.toString() ?: "")

            item.length?.let {
                lengthEt.setText(it.toString())
            }
            item.width?.let {
                widthEt.setText(it.toString())
            }
            item.height?.let {
                heightEt.setText(it.toString())
            }

            item.description?.let {
                descriptionEt.setText(it)
            }
        })

        viewModel.isThisTransportUpdated().observe(this, Observer<Boolean> {
            if (!it) {
                return@Observer
            }

            Log.d(TAG, "setViewModel: Updated")
            setResult(RESULT_UPDATED)
            backPress()
//            finish()
        })

        viewModel.isThisTransportDeleted().observe(this, Observer<Boolean> {
            if (!it) {
                return@Observer
            }

            Log.d(TAG, "setViewModel: Deleted")
            setResult(RESULT_DELETE)
            backPress()
        })


    }

    fun setValuesToViews() {
        Log.d(TAG, "setValuesToViews: Set values of transport ID: $transportId")
        pageTitleTv.text = getString(R.string.edit_transport)
        addEditBtn.text = getString(R.string.update)
//        deleteBtn.visibility = View.VISIBLE
        deleteIvBtn.visibility = View.VISIBLE

        viewModel.getThisTransport(transportId)
    }

    fun inputValidation() {
        val nameTransport = nameEt.text.toString()
        val companyName = companyEt.text.toString()
        val modelTransport = modelEt.text.toString()
        val yearMadeString = yearEt.text.toString()
        val descriptionTransport = descriptionEt.text.toString()

        viewModel.inputValidation(nameTransport, companyName, modelTransport, yearMadeString, descriptionTransport)
    }

    fun addNewTransport() {
        val nameTransport = nameEt.text.toString()
        val companyName = companyEt.text.toString()
        val modelTransport = modelEt.text.toString()
        val yearMadeString = yearEt.text.toString()
        val descriptionTransport = descriptionEt.text.toString()
        val length = lengthEt.text.toString().toFloat()
        val width = widthEt.text.toString().toFloat()
        val height = widthEt.text.toString().toFloat()

        val transport = Transport(0,
            nameTransport,
            companyName,
            modelTransport,
            yearMadeString.toInt(),
            descriptionTransport,
            length,
            width,
            height)

//        Log.d(TAG, "addNewTransport: Add new Transport")
        viewModel.addNewTransport(transport)
    }

    fun updateTransport() {
        if (transport == null) {
            return
        }

        val nameTransport = nameEt.text.toString()
        val companyName = companyEt.text.toString()
        val modelTransport = modelEt.text.toString()
        val yearMadeString = yearEt.text.toString()
        val descriptionTransport = descriptionEt.text.toString()
        val length = lengthEt.text.toString().toFloat()
        val width = widthEt.text.toString().toFloat()
        val height = widthEt.text.toString().toFloat()

        transport?.let {
            it.name = nameTransport
            it.company = companyName
            it.model = modelTransport
            it.year = yearMadeString.toInt()
            it.description = descriptionTransport
            it.length = length
            it.width = width
            it.height = height

            Log.d(TAG, "addNewTransport: Update Transport")
            viewModel.updateThisTransport(it)
        }

//        transport!!.name = nameTransport
//        transport!!.company = companyName
//        transport!!.model = modelTransport
//        transport!!.year = yearMadeString.toInt()
//        transport!!.description = descriptionTransport
//
//        Log.d(TAG, "addNewTransport: Update Transport")
//        viewModel.updateThisTransport(transport!!)
    }

    fun setUnSuccessResult() {
        val resultIntent = Intent()
        resultIntent.putExtra("TEST_VALUE", "Hello from AddEditTransport, result Unsuccess")
        setResult(RESULT_CANCELED, resultIntent)

        backPress()
    }

    fun setSuccessResult() {
        val resultIntent = Intent()
        resultIntent.putExtra("TEST_VALUE", "Hello from AddEditTransport, result Success")
        setResult(RESULT_OK, resultIntent)

        backPress()
    }

    fun openAccessDialog() {
        val dialog = AccessDialog(R.string.are_you_sure_you_want_to_delete_this, object : AccessCanselListener {
            override fun access() {
                viewModel.deleteThisTransport(transportId)
            }

            override fun cansel() {

            }
        })

        dialog.show(supportFragmentManager, AccessDialog.DIALOG_TAG)
    }

    fun backPress() {
        onBackPressedDispatcher.onBackPressed()
        finish()
    }
}
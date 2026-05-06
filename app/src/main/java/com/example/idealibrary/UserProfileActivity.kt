package com.example.idealibrary

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color.red
import android.icu.text.Transliterator
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.*
import java.lang.StringBuilder

class UserProfileActivity : AppCompatActivity() {


    private var dataModel: ArrayList<DataModel>? = null


    private lateinit var listView: ListView
    private lateinit var adapter: CustomAdapter





    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_profile)

        val editText = findViewById<EditText>(R.id.editTextTextPersonName)
        var isEditable = true
        editText.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && isEditable) {
                isEditable = false // Disable editing
                editText.clearFocus() // Remove focus from EditText
                editText.isEnabled = false // Disable EditText
            }
        }

        val sharedPref = getSharedPreferences("userPref", Context.MODE_PRIVATE)
        val prefEditor = sharedPref.edit()
        val etName = findViewById<EditText>(R.id.editTextTextPersonName)
        listView = findViewById<ListView>(R.id.listView) as ListView
        listView.itemsCanFocus=false


        
        dataModel = ArrayList<DataModel>()
        dataModel!!.add(DataModel("Sports", false))
        dataModel!!.add(DataModel("Culture", false))
        dataModel!!.add(DataModel("Animals", false))
        dataModel!!.add(DataModel("Camping", false))
       /* dataModel!!.add(DataModel("Apple Pie", false))
        dataModel!!.add(DataModel("Banana Bread", false))
        dataModel!!.add(DataModel("Cupcake", false))
        dataModel!!.add(DataModel("Donut", false))
        dataModel!!.add(DataModel("Eclair", false))
        dataModel!!.add(DataModel("Froyo", false))
        dataModel!!.add(DataModel("Gingerbread", false))
        dataModel!!.add(DataModel("Honeycomb", false))
        dataModel!!.add(DataModel("Ice Cream Sandwich", false))
        dataModel!!.add(DataModel("Jelly Bean", false))
        dataModel!!.add(DataModel("Kitkat", false))
        dataModel!!.add(DataModel("Lollipop", false))
        dataModel!!.add(DataModel("Marshmallow", false))
        dataModel!!.add(DataModel("Nougat", false))
*/

        adapter = CustomAdapter(dataModel!!, applicationContext)
        listView.adapter = adapter
        //findViewById<TextView>(R.id.textView7).text="not clicked"
        listView.setOnItemClickListener  { _, _, position, _ ->
            val data: DataModel = dataModel!![position] as DataModel

            data.checked = !data.checked

          //  findViewById<TextView>(R.id.textView7).text=dataModel!!.get(position).name
            adapter.notifyDataSetChanged()

        }





        val intent = Intent(this, MainActivity::class.java)





        findViewById<Button>(R.id.button2).setOnClickListener(){

            if(findViewById<EditText>(R.id.editTextTextPersonName).text.isEmpty())
            {
                Toast.makeText(this,"Pleace enter a name to continue",Toast.LENGTH_SHORT).show()

            }
            else {
                var stringBuilder = StringBuilder()

                for (item in dataModel!!) {
                    if (item.checked)
                        stringBuilder.append(item.name).append(",")
                }


                prefEditor.apply {
                    putString("name", etName.text.toString())
                    putString("preferences", stringBuilder.toString())
                    apply()
                }

                    Toast.makeText(this, "Preferences are saved", Toast.LENGTH_SHORT).show()


                    startActivity(intent)

            }
        }

    }

    override fun onStart() {
        super.onStart()
        var uName = ""
        var uPref = ""

        val sharedPreferences: SharedPreferences =getSharedPreferences("userPref", Context.MODE_PRIVATE)

        uName=sharedPreferences.getString("name", "").toString()
        uPref=sharedPreferences.getString("preferences", "").toString()
        if(uName.isNotBlank())
        {
            findViewById<EditText>(R.id.editTextTextPersonName).setText(uName)
            for (item in dataModel!!)
            {
                if (uPref.contains(item.name.toString()))
                {
                    item.checked=!item.checked
                    adapter.notifyDataSetChanged()
                }
            }
        }



    }
//var list = stringBuilder.split(",")

}
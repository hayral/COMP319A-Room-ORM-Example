package com.hkn.roomtest

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.modifier.modifierLocalMapOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.room.Room
import com.hkn.roomtest.ui.theme.RoomTestTheme

val M : Modifier = Modifier
lateinit var todoDao : TodoDao
lateinit var categoryDao: CategoryDao


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()



        val db = Room.databaseBuilder(
            applicationContext,
            LocalDB::class.java, "mySqliteDB"
        ).allowMainThreadQueries().build()

        todoDao = db.todoDao()
        categoryDao = db.categoryDao()

        if (categoryDao.getAll().size == 0) categoryDao.insertAll(Category(0,"Default category"))

        setContent {
            RoomTestTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    App(innerPadding)
                }
            }
        }
    }

}

@Composable
fun AddTextField(label : String, placeHolderText : String, onClick : (text : String) -> Unit = {}){

    var text by remember { mutableStateOf("") }

    TextField(text, { text = it },
        label = { Text(label) },
        trailingIcon = {
            IconButton(onClick = { onClick(text); text = ""; })
            {
                Icon(Icons.Outlined.AddCircle,"")
            }
        },
        placeholder = {
            Text(placeHolderText, color = Color(.4f,.4f,.5f))
        },
        modifier =  M.fillMaxWidth()
    )
}


@Composable
fun App(innerPadding : PaddingValues) {

    var categories by remember { mutableStateOf( categoryDao.getAll() ) }
    var todoItems by remember { mutableStateOf( todoDao.getAll() ) }
    var selectedCategory by remember { mutableStateOf( categories.get(0).id ) }
    val context = LocalContext.current



    Column(M.fillMaxSize().padding(innerPadding)) {

        AddTextField("Add Category", "write new category here", {
            if (it.length == 0 ) Toast.makeText(context,"Type the name of new Category first",Toast.LENGTH_SHORT).show()
            else {
                categoryDao.insertAll(Category(0, it))
                categories = categoryDao.getAll()
            }
        })

        AddTextField("Add ToDo Item", "write new ToDo item description here",  {
            if (it.length == 0 ) Toast.makeText(context,"Type the description for a new ToDo item first",Toast.LENGTH_SHORT).show()
            else {
                todoDao.insertAll(TodoItem(0, it,selectedCategory))
                todoItems = todoDao.getAll()
            }
        })


        Column(M.fillMaxSize()) {
            Text("Categories and ToDo Items:", color = Color.Blue, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold)
            HorizontalDivider()
            for (c in categories) {
                Box(M.fillMaxWidth().background(if (selectedCategory == c.id) Color.LightGray else Color.Transparent).clickable(onClick =  { selectedCategory = c.id })) {
                    Text(c.name!!, M.align(Alignment.CenterStart))
                    RadioButton(selectedCategory == c.id, { selectedCategory = c.id }, M.align(Alignment.CenterEnd))
                }

                for (t in todoItems) {
                    if(t.categoryId == c.id) {
                        Box(M.fillMaxWidth()) {
                            Text("+ " + t.description!!, M.align(Alignment.CenterStart))
                            IconButton({
                                todoDao.delete(t)
                                todoItems = todoDao.getAll()
                            }, modifier = M.size(24.dp).align(Alignment.CenterEnd)) { Icon(Icons.Filled.Cancel,"",tint = Color.Red) }
                        }
                    }
                }
                HorizontalDivider()
            }
        }







    }
}


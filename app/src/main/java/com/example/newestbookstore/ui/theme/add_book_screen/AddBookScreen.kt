package com.example.newestbookstore.ui.theme.add_book_screen

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.newestbookstore.R
import com.example.newestbookstore.data.Book
import com.example.newestbookstore.ui.theme.BoxFilterColor
import com.example.newestbookstore.ui.theme.data.AddScreenObject
import com.example.newestbookstore.ui.theme.login.LoginButton
import com.example.newestbookstore.ui.theme.login.RoundedCornerTextField
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage


@Composable
fun AddBookScreen(
    navData: AddScreenObject = AddScreenObject(),
    onSaved: () -> Unit = {}
) {
    val cv = LocalContext.current.contentResolver
    val selectedCategory = remember {
        mutableStateOf(navData.category)
    }

    val title = remember {
        mutableStateOf(navData.title)
    }

    // val errorState = remember { mutableStateOf("") }

    val description = remember {
        mutableStateOf(navData.description)
    }
    val price = remember {
        mutableStateOf(navData.price)
    }

    val selectedImageUri = remember {
        mutableStateOf<Uri?>(null)
    }

//    val imageBitmap = remember {
//        var bitmap: Bitmap? = null
//        if (navData.imageUrl.isNotBlank()) {
//            try {
//                val base64Image = Base64.decode(navData.imageUrl, Base64.DEFAULT)
//                bitmap = BitmapFactory.decodeByteArray(
//                    base64Image,
//                    0, base64Image.size
//                )
//            } catch (e: IllegalArgumentException) {
//                Log.e("AddBookScreen", "Error decoding Base64 image", e)
//            }
//        }
//        mutableStateOf(bitmap)
//    }

    val firestore = remember {
        Firebase.firestore
    }

    val storage = remember { Firebase.storage }

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImageUri.value = uri
    }

    Image(
        painter = rememberAsyncImagePainter(
            model = selectedImageUri.value
        ),
        contentDescription = "BG",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
        alpha = 0.7f
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BoxFilterColor)
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 50.dp, end = 50.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.opened_book
            ),
            contentDescription = "Logo",
            modifier = Modifier
                .size(90.dp)
        )
        Spacer(Modifier.height(15.dp))
        Text(
            text = "Add new book",
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontSize = 25.sp,
            fontFamily = FontFamily.Serif
        )
        Spacer(Modifier.height(15.dp))
        RoundedCornerDropDownMenu(selectedCategory.value) { selectedItem ->
            selectedCategory.value = selectedItem
        }
        Spacer(Modifier.height(15.dp))
        RoundedCornerTextField(
            text = title.value,
            label = "Title"
        ) {
            title.value = it
        }
        Spacer(Modifier.height(15.dp))
        RoundedCornerTextField(
            maxLines = 5,
            singleLine = false,
            text = description.value,
            label = "Description"
        ) {
            description.value = it
        }
        Spacer(modifier = Modifier.height(15.dp))
        RoundedCornerTextField(
            text = price.value,
            label = "Price"
        ) {
            price.value = it
        }
        Spacer(modifier = Modifier.height(15.dp))
        LoginButton(
            text = "Select image"
        ) {
            imageLauncher.launch("image/*")
        }
        Spacer(modifier = Modifier.height(15.dp))
        LoginButton(text = "Save") {
            saveBookToFireStore(
                firestore,
                Book(
                    title = title.value,
                    description = description.value,
                    price = price.value,
                    category = selectedCategory.value,
                    imageUrl = imageToBase64(
                        selectedImageUri.value!!,
                        cv
                    )
                ),
                onSaved = {
                    onSaved()
                },
                onError = {

                }
            )
        }
    }
}


private fun imageToBase64(uri: Uri, contentResolver: ContentResolver): String {
    val inputStream = contentResolver.openInputStream(uri)
    val bytes = inputStream?.readBytes()
    return bytes?.let {
        Base64.encodeToString(it, Base64.DEFAULT)
    } ?: ""
}

private fun saveBookToFireStore(
    firestore: FirebaseFirestore,
    book: Book,
    onSaved: () -> Unit,
    onError: () -> Unit
) {
    val db = firestore.collection("books")
    val key = db.document().id
    db.document(key)
        .set(
            book.copy(key = key)
        )
        .addOnSuccessListener {
            onSaved()
        }
        .addOnFailureListener {
            onError()
        }
}
package com.example.ecommerceapp.view

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.ecommerceapp.model.PostResponseItems
import com.example.ecommerceapp.viewmodel.PostViewModel
import kotlin.collections.find


@SuppressLint("RememberReturnType")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullDetailsScreen(
    navHostController: NavHostController,
    postViewModel: PostViewModel,
    postId: Int   // unique id here.
) {
    val viewModel: PostViewModel = viewModel()

    Log.d("POSTITEM", "$postId")


    // Find the specific ApiResponse from the list using the postId.
    val postItem = viewModel.posts.collectAsState().value.find { userId ->
        userId.id == postId
    }


    Scaffold(topBar = {
        TopAppBar(
            title = {
                Text("Details Screen")
            }, navigationIcon = {
                IconButton(onClick = {
                    // TODO : Go to the Back Screen.
                    navHostController.popBackStack()
                }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Go Back",
                        Modifier.size(20.dp),
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Gray)
        )
    }) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (postItem != null && postItem.id != 0) {
                FullDetailsItem(post = postItem)
            } else {
                CircularProgressIndicator()
            }
        }
    }
}


@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun FullDetailsItem(post: PostResponseItems) {


    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(state = rememberScrollState())
            .padding(10.dp)
    ) {
        Log.d("TASDFG", post.imageUrl)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 200.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inversePrimary)
        ) {

            GlideImage(
                model = post.imageUrl,
                contentDescription = "image_url",
                modifier = Modifier.size(height = 300.dp, width = 400.dp),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.height(16.dp))


        Column(modifier = Modifier.fillMaxWidth()) {

            Text(
                text = post.shortDescription,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = post.fullDescription,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

        }
    }
}


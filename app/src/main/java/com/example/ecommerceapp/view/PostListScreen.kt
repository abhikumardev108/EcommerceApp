package com.example.ecommerceapp.view

import android.annotation.SuppressLint
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.ecommerceapp.model.PostResponseItems
import com.example.ecommerceapp.navigation.Screen
import com.example.ecommerceapp.ui.theme.Colors
import com.example.ecommerceapp.viewmodel.CartViewModel
import com.example.ecommerceapp.viewmodel.PostViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostListScreen(
    postViewModel: PostViewModel,
    cartViewModel: CartViewModel,
    navHostController: NavHostController,
) {

    //  Collect the list directly as state (List<PostResponseItems>)
    val postsToDisplay by postViewModel.filteredPosts.collectAsState()

    // If we have a loading state in ViewModel, collect it too
    val isLoading by postViewModel.isLoading.collectAsState()


    val searchQuery by postViewModel.searchQuery.collectAsState()
    var isSearchVisible by remember { mutableStateOf(false) }

    val cartItems by cartViewModel.cartItems.collectAsState()
    val cartItemsCount = cartItems.size



    Scaffold(floatingActionButton = {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomEnd
        ) {
            BadgedBox(
                badge = {
                    if (cartItemsCount > 0) {
                        Badge {
                            Text(text = cartItemsCount.toString())
                        }
                    }
                }) {
                FloatingActionButton(
                    onClick = {
                        navHostController.navigate(route = Screen.CartScreen.route)
                    }, modifier = Modifier
                        .size(56.dp)
                        .padding(4.dp),
                    containerColor = Color.White
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = "add items."
                    )
                }
            }
        }
    }, topBar = {
        TopAppBar(
            title = {
                if (isSearchVisible) {
                    TextField(
                        value = searchQuery,
                        onValueChange = { query ->
                            postViewModel.onSearchQueryChange(query)
                        },
                        placeholder = { Text("Search") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = TextStyle(color = Color.Black, fontSize = 18.sp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.White,
                            unfocusedIndicatorColor = Color.LightGray
                        )
                    )
                } else {
                    Text("PostListScreen")
                }
            }, actions = {
                IconButton(onClick = {
                    isSearchVisible = !isSearchVisible
                    if (!isSearchVisible) {
                        postViewModel.onSearchQueryChange("")
                    }
                }) {
                    Icon(
                        imageVector = if (isSearchVisible) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = "Search"
                    )
                }
            }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.LightGray)
        )
    }) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            if (isLoading && postsToDisplay.isEmpty()) {
                CircularProgressIndicator()
            } else {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(
                        items = postsToDisplay,
                        key = { it.id } // Stable key for performance
                    ) { post ->
                        val itemInCart = cartItems.find { it.post.id == post.id }
                        val quantityInCart = itemInCart?.quantity ?: 0

                        PostCardItem(
                            post = post,
                            quantityInCart = quantityInCart,
                            onAddItem = { cartViewModel.addItemToCart(post) },
                            onRemoveItem = {
                                itemInCart?.let {
                                    cartViewModel.removeItemFromCart(it)
                                }
                            },
                            navHostController = navHostController
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun PostCardItem(
    post: PostResponseItems,
    quantityInCart: Int,
    onAddItem: () -> Unit,
    onRemoveItem: () -> Unit,
    navHostController: NavHostController
) {

//    var isExpanded by remember { mutableStateOf(quantityInCart > 0) }

    val isExpanded = quantityInCart > 0

    val isMaxLimitReached = quantityInCart >= post.quantityLeft
    val isCompletelyOutOfStock = post.quantityLeft == 0

    val isCardDisabled = isMaxLimitReached || isCompletelyOutOfStock

    val context = LocalContext.current

    Card(
        modifier = Modifier
            .clickable {
                navHostController.navigate("details_screen/${post.id}")
            }
            .fillMaxWidth()
            .heightIn(min = 200.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inversePrimary)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth(1f)
                .wrapContentSize()
                .padding(10.dp),
        ) {
            Log.d("TASDFG", post.imageUrl)

            Card(
                shape = RoundedCornerShape(20.dp)
            ) {
                GlideImage(
                    model = post.imageUrl,
                    contentDescription = "image_url",
                    Modifier
                        .size(height = 200.dp, width = 400.dp)
                        .background(color = Colors.White),
                    contentScale = ContentScale.Crop
                )

            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = post.name, fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = post.shortDescription,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                )

                Spacer(modifier = Modifier.height(5.dp))

                Row() {
                    Text(
                        text = "Qnt. ${post.quantityLeft}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )

                    Spacer(modifier = Modifier.width(40.dp))

                    if (post.pricePerKg != 0) {
                        Text(
                            text = "$ ${post.pricePerKg}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        )
                    } else {
                        Text(
                            text = "$ ${post.pricePerLiter}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }
        }


        // this is for to add/remove items in a cart
        Card(
            modifier = Modifier
                .padding(10.dp)
                .size(width = 100.dp, height = 40.dp)
                .align(alignment = AbsoluteAlignment.Right)
                .wrapContentSize(align = Alignment.Center),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {

            if (!isExpanded) {
                Button(
                    onClick = {
//                    isExpanded = true
                        onAddItem()
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = "add")
                }
            }


            // for card animation.
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandHorizontally(),
                exit = shrinkHorizontally()
            ) {

                if (isCompletelyOutOfStock) {
                    Toast.makeText(context, "Out of stock", Toast.LENGTH_SHORT).show()
                } else if (quantityInCart == 0) {
                    Button(
                        onClick = onAddItem,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(text = "Add")
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = {
                            onRemoveItem()
                        }) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = "Remove")
                        }

                        Text(
                            text = "$quantityInCart",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Normal
                        )

                        IconButton(onClick = {
                            onAddItem()
                        }) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Add",
                                tint = if (isMaxLimitReached) Color.Gray else Color.White
                            )
                        }
                    }
                }
            }
        }
        if (isMaxLimitReached && !isCompletelyOutOfStock) {
            Toast.makeText(context, "Max Quantity reached", Toast.LENGTH_SHORT).show()
        }

    }

}


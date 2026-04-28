package com.moodle.lms.ui.screen

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.SubcomposeAsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.moodle.lms.R
import com.moodle.lms.domain.model.Course
import com.moodle.lms.fromHtmlToPlainText
import com.moodle.lms.headerGradientForIndex
import com.moodle.lms.toFormattedDate
import com.moodle.lms.ui.component.ErrorView
import com.moodle.lms.ui.component.LoadingView
import com.moodle.lms.ui.state.UiState
import com.moodle.lms.ui.theme.MoodleOrange
import com.moodle.lms.ui.theme.SuccessGreen
import com.moodle.lms.ui.theme.fontFamilyMulish
import com.moodle.lms.ui.viewmodel.CoursesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursesScreen(
    viewModel: CoursesViewModel,
    onCourseClick: (Course) -> Unit
) {
    val coursesState by viewModel.coursesState.collectAsState()

    Scaffold(
        containerColor = Color.LightGray.copy(alpha = 0.1f),

    ) { padding ->

        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()

        ) {

            when (val state = coursesState) {

                UiState.Loading -> LoadingView()

                is UiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = viewModel::loadCourses
                )

                is UiState.Success -> {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                    ) {

                        Spacer(modifier = Modifier.height(20.dp))

                        var searchQuery by remember { mutableStateOf("") }

                        CoursesTopSection(
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it },
                            onRefreshClick = { viewModel.loadCourses() }
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            val filteredCourses = state.data
                                .filter {
                                    it.title.contains(searchQuery, ignoreCase = true)
                                }
                                .reversed()


                            itemsIndexed(filteredCourses) { index, course ->
                                ModernCourseCard(
                                    course = course,
                                    gradient = headerGradientForIndex(index),
                                    onCourseClick = onCourseClick
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(100.dp))

                    }
                }

                UiState.Idle ->{

                }
                is UiState.Loaded<*> -> {

                }
            }
        }
    }
}

@Composable
fun CoursesTopSection(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onRefreshClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
    )
    {

        // 🔹 Top Row (Title + Refresh)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopEnd
        )
        {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(30))
                    .background(Color.White),
                contentAlignment = Alignment.TopEnd
            ) {

                IconButton(onClick = onRefreshClick) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = MoodleOrange
                    )
                }
            }

        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.my_courses),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamilyMulish
        )

        Spacer(modifier = Modifier.height(26.dp))

        // 🔹 Search Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White),
            contentAlignment = Alignment.CenterStart
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = Color.Gray
                )

                Spacer(modifier = Modifier.width(8.dp))

                androidx.compose.material3.TextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_courses),
                            color = Color.Gray,
                            fontSize = 14.sp,
                            fontFamily = fontFamilyMulish
                        )
                    },
                    singleLine = true,
                    colors = androidx.compose.material3.TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}



@Composable
fun ModernCourseCard(
    course: Course,
    onCourseClick: (Course) -> Unit,
    gradient: Brush
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCourseClick(course) },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Column {

            CourseImage(
                imageUrl = course.courseimage,
                gradient  = gradient,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )


            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            )
            {


                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = course.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamilyMulish
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // 🔹 Short Name Badge
                    Text(
                        text = course.shortName ?: "",
                        fontSize = 10.sp, // caption equivalent
                        fontWeight = FontWeight.Medium,
                        color = MoodleOrange,
                        fontFamily = fontFamilyMulish,
                        modifier = Modifier
                            .background(
                                color = MoodleOrange.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // 🔹 Summary (if available)
                    if (course.summary?.isNotEmpty() == true) {
                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = course.summary.fromHtmlToPlainText(),
                            fontSize = 10.sp,
                            color = Color.Gray,
                            maxLines = 2,
                            fontFamily = fontFamilyMulish,
                            lineHeight = 16.sp,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Start
                        )
                    }





                    val targetProgress = (course.progress ?: 0) / 100f

                    var startAnimation by remember { mutableStateOf(false) }

                    val animatedProgress by animateFloatAsState(
                        targetValue = if (startAnimation) targetProgress else 0f,
                        animationSpec = tween(
                            durationMillis = 1000,
                            easing = FastOutSlowInEasing
                        ),
                        label = ""
                    )

                    LaunchedEffect(Unit) {
                        startAnimation = true
                    }


                    if (course.progress != null && course.progress != 0) {



                        Spacer(modifier = Modifier.height(4.dp))

                        Box {

                            Text(
                                text = stringResource(R.string.progress),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamilyMulish,
                                color = Color.Gray,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start
                            )

                            Text(
                                text = "${course.progress}%",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamilyMulish,
                                color = SuccessGreen,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )

                        }

                        LinearProgressIndicator(
                            progress = animatedProgress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = SuccessGreen,
                            trackColor = Color.LightGray.copy(alpha = 0.3f)
                        )



                    }

                    Spacer(modifier = Modifier.height(4.dp))


                    // 🔹 DATE ROW
                    course.startDate?.let { date ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = Color.Gray
                            )

                            Text(
                                text = "Started: ${date.toFormattedDate()}",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                fontFamily = fontFamilyMulish
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }


                }
            }
        }


    }
}

@Composable
fun CourseImageBackground(
    gradient: Brush,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        contentAlignment = Alignment.Center,
        content = content
    )
}


@Composable
fun CourseImage(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    gradient: Brush
) {
    val context = LocalContext.current

    val imageLoader = remember {
        ImageLoader.Builder(context)
            .components {
                add(SvgDecoder.Factory())
            }
            .build()
    }

    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        imageLoader = imageLoader,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier,

        // 🔵 LOADING UI
        loading = {
            CourseImageBackground (gradient){
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            }
        },

        // 🔴 ERROR OR NULL UI
        error = {
            CourseImageBackground(gradient) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    )
}


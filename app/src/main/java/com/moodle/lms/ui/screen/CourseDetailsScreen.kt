package com.moodle.lms.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.moodle.lms.R
import com.moodle.lms.domain.model.Course
import com.moodle.lms.domain.model.CourseModule
import com.moodle.lms.domain.model.CourseSection
import com.moodle.lms.fromHtmlToPlainText
import com.moodle.lms.ui.component.ErrorView
import com.moodle.lms.ui.component.LoadingView
import com.moodle.lms.ui.state.UiState
import com.moodle.lms.ui.theme.*
import com.moodle.lms.ui.viewmodel.CourseDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailsScreen(
    course: Course,
    viewModel: CourseDetailViewModel,
    navController: NavController
) {

    val state = viewModel.state

    LaunchedEffect(Unit) {
        if (state is UiState.Idle) {
            viewModel.load(course.id)
        }
    }

    Scaffold( containerColor = Color.LightGray.copy(alpha = 0.1f),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = course.shortName ?: "",
                        fontFamily = fontFamilyMulish,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    CourseMenu(viewModel, course)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )

        }
    ) { padding ->

        Box(modifier = Modifier.padding(padding)) {

            when (state) {

                is UiState.Idle -> Unit

                is UiState.Loading -> {
                    LoadingView(Modifier)
                }

                is UiState.Error -> {
                    ErrorView(
                        message = state.message,
                        onRetry = { viewModel.refresh(course.id) }
                    )
                }

                is UiState.Loaded -> {
                    CourseContent(
                        course = course,
                        sections = state.data,
                        viewModel = viewModel
                    )
                }

                is UiState.Success<*> -> {

                }
            }
        }
    }
}



@Composable
fun CourseContent(
    course: Course,
    sections: List<CourseSection>,
    viewModel: CourseDetailViewModel
) {

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {

        item {
            CourseHeader(course)

            Spacer(modifier = Modifier.height(10.dp))

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.LightGray.copy(alpha = 0.4f))
            )

            StatsBar(sections, course)

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Color.LightGray.copy(alpha = 0.2f))
            )
        }

        items(
            items = sections,
            key = { it.id }
        ) { section ->
            SectionView(section, viewModel)
        }
    }
}


@Composable
fun CourseHeader(course: Course) {

    Column {

        // IMAGE (SVG + fallback assumed via Coil/SVG handler)
        Box(
            modifier = Modifier
                .height(180.dp)
                .fillMaxWidth()
        ) {
            CourseImage(course.courseimage, gradient = Brush.linearGradient(
                colors = listOf(
                    PinkColor,
                    PurpleColor
                ),
                start = Offset.Zero,
                end = Offset.Infinite
            ))
        }

        Column(modifier = Modifier.padding(12.dp)) {

            Text(
                text = course.title,
                fontSize = 18.sp,
                fontFamily = fontFamilyMulish,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (course.summary?.isNotEmpty() == true) {
                Text(
                    text = course.summary.fromHtmlToPlainText(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = fontFamilyMulish,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 18.sp,
                    color = Color.Gray,
                    maxLines = 3
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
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
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamilyMulish,
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )

                    Text(
                        text = "${course.progress}%",
                        fontSize = 12.sp,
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

        }
    }
}

@Composable
fun StatsBar(sections: List<CourseSection>, course: Course) {

    val activitiesCount = sections.sumOf { it.modules?.size ?: 0 }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))

            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        StatItem(
            modifier = Modifier.weight(1f),
            icon = Icons.Default.List,
            value = sections.size.toString(),
            label = stringResource(R.string.sections)
        )

        // Divider
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(40.dp)
                .background(Color.LightGray.copy(alpha = 0.5f))
        )

        StatItem(
            modifier = Modifier.weight(1f),
            icon = Icons.Default.GridView,
            value = activitiesCount.toString(),
            label = stringResource(R.string.activities)
        )
    }
}
@Composable
fun StatItem(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    label: String
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = OrangeColor, // orange accent
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamilyMulish
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray,
            fontFamily = fontFamilyMulish
        )
    }
}

@Composable
fun SectionView(
    section: CourseSection,
    viewModel: CourseDetailViewModel
) {

    Column {

        // HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.toggleSection(section.id) }
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column {
                Text(section.name, fontWeight = FontWeight.SemiBold, fontFamily = fontFamilyMulish,)

                Text(
                    stringResource(R.string.activities_string, section.modules?.size ?: 0),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = fontFamilyMulish,
                )
            }

            Icon(
                imageVector = if (viewModel.isExpanded(section.id))
                    Icons.Default.KeyboardArrowUp
                else Icons.Default.KeyboardArrowDown,
                contentDescription = null
            )
        }

        // CONTENT
        AnimatedVisibility(viewModel.isExpanded(section.id)) {

            Column {

                if (section.summary.isNotEmpty()) {
                    Text(
                        text = section.summary,
                        fontFamily = fontFamilyMulish,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }

                section.modules?.filter { it.visible == 1 }?.forEach { module ->

                    ModuleRow(module)

                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.LightGray.copy(alpha = 0.4f))
                    )

                }
            }
        }
    }
}

@Composable
fun ModuleRow(module: CourseModule) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = module.icon,
            contentDescription = null,
            tint = MoodleOrange,
            modifier = Modifier
                .size(32.dp)
                .background(MoodleOrange.copy(0.1f))
                .padding(6.dp)
        )

        Column(modifier = Modifier
            .weight(1f)
            .padding(start = 10.dp)) {
            Text(module.name, fontFamily = fontFamilyMulish,)
            Text(
                module.moduleTypeName,
                fontFamily = fontFamilyMulish,
                style = MaterialTheme.typography.labelSmall
            )
        }

        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color.Gray
        )
    }
}

@Composable
fun CourseMenu(
    viewModel: CourseDetailViewModel,
    course: Course
) {
    var expanded by remember { mutableStateOf(false) }

    Box {

        IconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = null
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White.copy(alpha = 0.9f), // soft blue like screenshot
            tonalElevation = 6.dp
        ) {

            DropdownMenuItem(
                leadingIcon = {
                    Icon(Icons.Default.KeyboardArrowDown, null,
                        tint = MoodleOrange)
                },
                text = { Text(stringResource(R.string.expand_all), fontFamily = fontFamilyMulish) },
                onClick = {
                    expanded = false
                    viewModel.expandAll()
                }
            )

            DropdownMenuItem(
                leadingIcon = {
                    Icon(Icons.Default.KeyboardArrowUp, null,
                        tint = MoodleOrange)
                },
                text = { Text(stringResource(R.string.collapse_all), fontFamily = fontFamilyMulish) },
                onClick = {
                    expanded = false
                    viewModel.collapseAll()
                }
            )

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.LightGray.copy(alpha = 0.4f))
            )


            DropdownMenuItem(
                leadingIcon = {
                    Icon(Icons.Default.Refresh, null,
                        tint = MoodleOrange)
                },
                text = { Text(stringResource(R.string.refresh), fontFamily = fontFamilyMulish) },
                onClick = {
                    expanded = false
                    viewModel.refresh(course.id)
                }
            )
        }
    }
}

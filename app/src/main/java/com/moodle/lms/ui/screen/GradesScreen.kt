package com.moodle.lms.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moodle.lms.R
import com.moodle.lms.domain.model.Course
import com.moodle.lms.domain.model.GradeItem
import com.moodle.lms.ui.theme.BackColor
import com.moodle.lms.ui.theme.GreenColor
import com.moodle.lms.ui.theme.MoodleOrange
import com.moodle.lms.ui.theme.OrangeColor
import com.moodle.lms.ui.theme.SuccessGreen
import com.moodle.lms.ui.theme.fontFamilyMulish
import com.moodle.lms.ui.viewmodel.GradesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradesScreen(viewModel: GradesViewModel) {

    val courses by viewModel.courses.collectAsState()

    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        containerColor = Color.LightGray.copy(alpha = 0.1f),
        topBar = {

        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
            )
            {


                Spacer(modifier = Modifier.height(20.dp))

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

                        IconButton(onClick = {}) {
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
                    text = stringResource(R.string.grades),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamilyMulish
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = stringResource(R.string.overview),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamilyMulish
                )

                Spacer(modifier = Modifier.height(16.dp))

            }

            // 🔥 Top Analytics
            AnalyticsSection(courses)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.course_grades),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fontFamilyMulish
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 📚 Course List
            CoursesList(
                courses = courses,
                onClick = { selectedCourse = it }
            )
        }
    }

    // 📌 Bottom Sheet
    if (selectedCourse != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedCourse = null },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            CourseDetailSheet(course = selectedCourse!!)
        }
    }
}

@Composable
fun AnalyticsSection(courses: List<Course>) {

    val totalCourses = courses.size
    val completed = courses.count { it.progress == 100 }
    val avgProgress =
        if (courses.isNotEmpty()) courses.map { it.progress }.average() else 0.0

    LazyRow (
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            AnalyticsCard(stringResource(R.string.courses), totalCourses.toString(), OrangeColor,Icons.Default.School)

        }
        item{
            AnalyticsCard(
                stringResource(R.string.avg_progress),
                "${avgProgress.toInt()}%",
                GreenColor,Icons.Default.ShowChart
            )
        }

        item {
            AnalyticsCard(stringResource(R.string.completed), completed.toString(), GreenColor,Icons.Default.Done)

        }

    }
}

@Composable
fun AnalyticsCard(title: String, value: String, color: Color,icon: ImageVector) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .height(130.dp)
            .width(140.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Icon(
                imageVector =  icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(30.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(value, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(title, fontSize = 12.sp, color = Color.Black)
        }
    }
}

@Composable
fun CoursesList(
    courses: List<Course>,
    onClick: (Course) -> Unit,
) {

    Column(
        modifier = Modifier

    ) {

        courses.forEach { course ->
            CourseRow(course, onClick)

            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}


@Composable
fun CourseRow(course: Course, onClick: (Course) -> Unit) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(course) }
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(BackColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.MenuBook, contentDescription = null, tint = OrangeColor)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(course.title, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, fontFamily = fontFamilyMulish)
            Text(stringResource(R.string._3_grade_items), fontSize = 12.sp, color = Color.Gray)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = "${course.progress}%",
            color = SuccessGreen,
            fontWeight = FontWeight.Bold, fontFamily = fontFamilyMulish
        )
    }
}


@Composable
fun CourseDetailSheet(course: Course) {

    Column(
        modifier = Modifier
            .fillMaxHeight(0.95f)
            .background(Color.White)
            .padding(16.dp)
    ) {

        Text(
            text = course.title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "${course.progress}%",
            fontSize = 40.sp,
            color = SuccessGreen,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(course.gradeItems ?: emptyList()) { item ->
                GradeRow(item)

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun GradeRow(item: GradeItem) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.LightGray.copy(alpha = 0.2f))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // 📄 Icon
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(BackColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                tint = OrangeColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // 📝 Title + subtitle
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.itemName,
                fontFamily = fontFamilyMulish,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )

            Text(text = stringResource(R.string.assignment), fontSize = 12.sp, color = Color.Gray)
        }

        // 📊 Grade / Status
        Text(
            text = item.grade?.let { "${it}%" } ?: stringResource(R.string.n_a),
            fontFamily = fontFamilyMulish,
            fontWeight = FontWeight.Bold,
            color = if (item.grade != null) SuccessGreen else Color.Gray,
            fontSize = 14.sp
        )
    }
}



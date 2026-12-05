package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.example.domain.model.ExercisePoseType

@Composable
fun ExercisePoseIllustration(
  poseType: ExercisePoseType,
  modifier: Modifier = Modifier,
) {
  val bg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
  val bodyColor = MaterialTheme.colorScheme.onSurface
  val primaryColor = MaterialTheme.colorScheme.primary
  val accentColor = MaterialTheme.colorScheme.secondary
  val guideLine = MaterialTheme.colorScheme.outline

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(bg)
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val strokeBody = (minOf(w, h) * 0.055f).coerceIn(4f, 14f)
      val jointR = strokeBody * 0.62f
      val headR = strokeBody * 1.35f

      // Floor / base reference line
      drawLine(
        color = guideLine,
        start = Offset(w * 0.1f, h * 0.84f),
        end = Offset(w * 0.9f, h * 0.84f),
        strokeWidth = 3f,
        cap = StrokeCap.Round,
      )

      when (poseType) {
        ExercisePoseType.PUSH_UP -> {
          val ankle = Offset(w * 0.20f, h * 0.80f)
          val hip = Offset(w * 0.45f, h * 0.66f)
          val shoulder = Offset(w * 0.68f, h * 0.52f)
          val hand = Offset(w * 0.72f, h * 0.82f)
          val head = Offset(w * 0.78f, h * 0.46f)
          drawLimb(ankle, hip, bodyColor, strokeBody)
          drawLimb(hip, shoulder, bodyColor, strokeBody)
          drawLimb(shoulder, hand, primaryColor, strokeBody)
          drawHead(head, headR, bodyColor)
          drawJoint(shoulder, jointR, accentColor)
          drawJoint(hip, jointR, accentColor)
          drawMotionArrow(Offset(w * 0.60f, h * 0.30f), Offset(w * 0.60f, h * 0.44f), accentColor)
        }
        ExercisePoseType.SQUAT -> {
          val foot = Offset(w * 0.46f, h * 0.83f)
          val knee = Offset(w * 0.60f, h * 0.64f)
          val hip = Offset(w * 0.38f, h * 0.61f)
          val shoulder = Offset(w * 0.48f, h * 0.36f)
          val hand = Offset(w * 0.70f, h * 0.38f)
          val head = Offset(w * 0.50f, h * 0.25f)
          drawLimb(foot, knee, primaryColor, strokeBody)
          drawLimb(knee, hip, primaryColor, strokeBody)
          drawLimb(hip, shoulder, bodyColor, strokeBody)
          drawLimb(shoulder, hand, bodyColor, strokeBody * 0.8f)
          drawHead(head, headR, bodyColor)
          drawJoint(knee, jointR, accentColor)
          drawJoint(hip, jointR, accentColor)
          drawMotionArrow(Offset(w * 0.26f, h * 0.44f), Offset(w * 0.26f, h * 0.62f), accentColor)
        }
        ExercisePoseType.PLANK -> {
          val ankle = Offset(w * 0.18f, h * 0.81f)
          val hip = Offset(w * 0.46f, h * 0.67f)
          val shoulder = Offset(w * 0.70f, h * 0.60f)
          val elbow = Offset(w * 0.71f, h * 0.81f)
          val hand = Offset(w * 0.82f, h * 0.81f)
          val head = Offset(w * 0.80f, h * 0.55f)
          drawLimb(ankle, hip, bodyColor, strokeBody)
          drawLimb(hip, shoulder, primaryColor, strokeBody)
          drawLimb(shoulder, elbow, bodyColor, strokeBody)
          drawLimb(elbow, hand, bodyColor, strokeBody)
          drawHead(head, headR, bodyColor)
          drawJoint(hip, jointR, accentColor)
          drawLine(
            color = primaryColor.copy(alpha = 0.5f),
            start = Offset(w * 0.20f, h * 0.50f),
            end = Offset(w * 0.75f, h * 0.50f),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
          )
        }
        ExercisePoseType.LUNGES -> {
          val backFoot = Offset(w * 0.26f, h * 0.83f)
          val backKnee = Offset(w * 0.35f, h * 0.74f)
          val hip = Offset(w * 0.44f, h * 0.54f)
          val frontKnee = Offset(w * 0.65f, h * 0.60f)
          val frontFoot = Offset(w * 0.66f, h * 0.83f)
          val shoulder = Offset(w * 0.45f, h * 0.30f)
          val head = Offset(w * 0.46f, h * 0.19f)
          drawLimb(backFoot, backKnee, bodyColor, strokeBody)
          drawLimb(backKnee, hip, bodyColor, strokeBody)
          drawLimb(hip, frontKnee, primaryColor, strokeBody)
          drawLimb(frontKnee, frontFoot, primaryColor, strokeBody)
          drawLimb(hip, shoulder, bodyColor, strokeBody)
          drawHead(head, headR, bodyColor)
          drawJoint(frontKnee, jointR, accentColor)
          drawJoint(hip, jointR, accentColor)
        }
        ExercisePoseType.SIT_UP -> {
          val hip = Offset(w * 0.46f, h * 0.79f)
          val knee = Offset(w * 0.65f, h * 0.58f)
          val foot = Offset(w * 0.78f, h * 0.82f)
          val shoulder = Offset(w * 0.32f, h * 0.53f)
          val head = Offset(w * 0.26f, h * 0.42f)
          drawLimb(hip, knee, bodyColor, strokeBody)
          drawLimb(knee, foot, bodyColor, strokeBody)
          drawLimb(hip, shoulder, primaryColor, strokeBody)
          drawLimb(shoulder, Offset(w * 0.48f, h * 0.52f), bodyColor, strokeBody * 0.8f)
          drawHead(head, headR, bodyColor)
          drawMotionArrow(Offset(w * 0.26f, h * 0.64f), Offset(w * 0.42f, h * 0.45f), accentColor)
        }
        ExercisePoseType.PULL_UP -> {
          // Top bar
          drawLine(
            color = guideLine,
            start = Offset(w * 0.22f, h * 0.16f),
            end = Offset(w * 0.78f, h * 0.16f),
            strokeWidth = strokeBody * 0.9f,
            cap = StrokeCap.Round,
          )
          val leftHand = Offset(w * 0.36f, h * 0.16f)
          val rightHand = Offset(w * 0.64f, h * 0.16f)
          val leftShoulder = Offset(w * 0.42f, h * 0.36f)
          val rightShoulder = Offset(w * 0.58f, h * 0.36f)
          val hip = Offset(w * 0.50f, h * 0.58f)
          val feet = Offset(w * 0.50f, h * 0.78f)
          val head = Offset(w * 0.50f, h * 0.26f)
          drawLimb(leftHand, leftShoulder, primaryColor, strokeBody * 0.85f)
          drawLimb(rightHand, rightShoulder, primaryColor, strokeBody * 0.85f)
          drawLimb(leftShoulder, rightShoulder, bodyColor, strokeBody)
          drawLimb(Offset(w * 0.50f, h * 0.36f), hip, bodyColor, strokeBody * 1.1f)
          drawLimb(hip, feet, bodyColor, strokeBody)
          drawHead(head, headR, bodyColor)
          drawMotionArrow(Offset(w * 0.74f, h * 0.55f), Offset(w * 0.74f, h * 0.30f), accentColor)
        }
        ExercisePoseType.PIKE_PUSH_UP -> {
          val foot = Offset(w * 0.22f, h * 0.82f)
          val hip = Offset(w * 0.48f, h * 0.34f)
          val shoulder = Offset(w * 0.66f, h * 0.56f)
          val hand = Offset(w * 0.74f, h * 0.82f)
          val head = Offset(w * 0.70f, h * 0.66f)
          drawLimb(foot, hip, bodyColor, strokeBody)
          drawLimb(hip, shoulder, primaryColor, strokeBody)
          drawLimb(shoulder, hand, primaryColor, strokeBody)
          drawHead(head, headR, bodyColor)
          drawJoint(shoulder, jointR, accentColor)
        }
        ExercisePoseType.TRICEP_DIP -> {
          // Chair block
          drawRect(
            color = guideLine.copy(alpha = 0.5f),
            topLeft = Offset(w * 0.18f, h * 0.54f),
            size = Size(w * 0.24f, h * 0.30f),
          )
          val hand = Offset(w * 0.39f, h * 0.54f)
          val shoulder = Offset(w * 0.46f, h * 0.44f)
          val hip = Offset(w * 0.50f, h * 0.64f)
          val knee = Offset(w * 0.68f, h * 0.64f)
          val foot = Offset(w * 0.69f, h * 0.83f)
          val head = Offset(w * 0.47f, h * 0.31f)
          drawLimb(hand, shoulder, primaryColor, strokeBody)
          drawLimb(shoulder, hip, bodyColor, strokeBody)
          drawLimb(hip, knee, bodyColor, strokeBody)
          drawLimb(knee, foot, bodyColor, strokeBody)
          drawHead(head, headR, bodyColor)
          drawJoint(shoulder, jointR, accentColor)
        }
        ExercisePoseType.SUPERMAN_HOLD -> {
          val feet = Offset(w * 0.16f, h * 0.66f)
          val hip = Offset(w * 0.44f, h * 0.78f)
          val chest = Offset(w * 0.64f, h * 0.74f)
          val hands = Offset(w * 0.84f, h * 0.60f)
          val head = Offset(w * 0.72f, h * 0.64f)
          drawLimb(feet, hip, primaryColor, strokeBody)
          drawLimb(hip, chest, bodyColor, strokeBody)
          drawLimb(chest, hands, primaryColor, strokeBody)
          drawHead(head, headR, bodyColor)
          drawJoint(hip, jointR, accentColor)
        }
        ExercisePoseType.LEG_PRESS -> {
          // Machine seat + sled
          drawLine(guideLine, Offset(w * 0.22f, h * 0.72f), Offset(w * 0.44f, h * 0.72f), 8f)
          drawLine(guideLine, Offset(w * 0.22f, h * 0.72f), Offset(w * 0.18f, h * 0.46f), 8f)
          drawLine(primaryColor, Offset(w * 0.74f, h * 0.26f), Offset(w * 0.82f, h * 0.54f), 10f)
          val hip = Offset(w * 0.32f, h * 0.68f)
          val knee = Offset(w * 0.56f, h * 0.52f)
          val foot = Offset(w * 0.76f, h * 0.42f)
          val shoulder = Offset(w * 0.24f, h * 0.48f)
          val head = Offset(w * 0.22f, h * 0.36f)
          drawLimb(hip, shoulder, bodyColor, strokeBody)
          drawLimb(hip, knee, primaryColor, strokeBody)
          drawLimb(knee, foot, primaryColor, strokeBody)
          drawHead(head, headR, bodyColor)
          drawMotionArrow(Offset(w * 0.62f, h * 0.28f), Offset(w * 0.74f, h * 0.20f), accentColor)
        }
        ExercisePoseType.CHEST_PRESS_MACHINE, ExercisePoseType.SEATED_ROW -> {
          // Machine upright & seat
          drawLine(guideLine, Offset(w * 0.32f, h * 0.64f), Offset(w * 0.50f, h * 0.64f), 8f)
          drawLine(guideLine, Offset(w * 0.32f, h * 0.34f), Offset(w * 0.32f, h * 0.82f), 8f)
          val hip = Offset(w * 0.39f, h * 0.60f)
          val knee = Offset(w * 0.54f, h * 0.62f)
          val foot = Offset(w * 0.54f, h * 0.83f)
          val shoulder = Offset(w * 0.39f, h * 0.38f)
          val hand = Offset(w * 0.68f, h * 0.40f)
          val head = Offset(w * 0.39f, h * 0.26f)
          drawLimb(hip, knee, bodyColor, strokeBody)
          drawLimb(knee, foot, bodyColor, strokeBody)
          drawLimb(hip, shoulder, bodyColor, strokeBody)
          drawLimb(shoulder, hand, primaryColor, strokeBody)
          drawHead(head, headR, bodyColor)
          val isPush = poseType == ExercisePoseType.CHEST_PRESS_MACHINE
          if (isPush) {
            drawMotionArrow(Offset(w * 0.56f, h * 0.28f), Offset(w * 0.72f, h * 0.28f), accentColor)
          } else {
            drawMotionArrow(Offset(w * 0.72f, h * 0.28f), Offset(w * 0.56f, h * 0.28f), accentColor)
          }
        }
        ExercisePoseType.LAT_PULLDOWN -> {
          drawLine(guideLine, Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.28f), 4f)
          drawLine(primaryColor, Offset(w * 0.30f, h * 0.28f), Offset(w * 0.70f, h * 0.28f), 7f)
          drawLine(guideLine, Offset(w * 0.40f, h * 0.68f), Offset(w * 0.60f, h * 0.68f), 8f)
          val hip = Offset(w * 0.50f, h * 0.64f)
          val shoulderL = Offset(w * 0.43f, h * 0.42f)
          val shoulderR = Offset(w * 0.57f, h * 0.42f)
          val head = Offset(w * 0.50f, h * 0.31f)
          drawLimb(Offset(w * 0.34f, h * 0.28f), shoulderL, primaryColor, strokeBody * 0.85f)
          drawLimb(Offset(w * 0.66f, h * 0.28f), shoulderR, primaryColor, strokeBody * 0.85f)
          drawLimb(Offset(w * 0.50f, h * 0.42f), hip, bodyColor, strokeBody)
          drawLimb(hip, Offset(w * 0.58f, h * 0.82f), bodyColor, strokeBody)
          drawHead(head, headR, bodyColor)
          drawMotionArrow(Offset(w * 0.76f, h * 0.24f), Offset(w * 0.76f, h * 0.44f), accentColor)
        }
        ExercisePoseType.SHOULDER_PRESS_MACHINE -> {
          drawLine(guideLine, Offset(w * 0.38f, h * 0.66f), Offset(w * 0.60f, h * 0.66f), 8f)
          val hip = Offset(w * 0.46f, h * 0.62f)
          val shoulder = Offset(w * 0.46f, h * 0.40f)
          val hand = Offset(w * 0.46f, h * 0.18f)
          val head = Offset(w * 0.46f, h * 0.28f)
          drawLimb(hip, Offset(w * 0.62f, h * 0.64f), bodyColor, strokeBody)
          drawLimb(Offset(w * 0.62f, h * 0.64f), Offset(w * 0.62f, h * 0.83f), bodyColor, strokeBody)
          drawLimb(hip, shoulder, bodyColor, strokeBody)
          drawLimb(shoulder, hand, primaryColor, strokeBody)
          drawHead(head, headR, bodyColor)
          drawMotionArrow(Offset(w * 0.66f, h * 0.36f), Offset(w * 0.66f, h * 0.18f), accentColor)
        }
        ExercisePoseType.CABLE_CRUNCH -> {
          val knee = Offset(w * 0.38f, h * 0.82f)
          val hip = Offset(w * 0.38f, h * 0.58f)
          val shoulder = Offset(w * 0.56f, h * 0.46f)
          val head = Offset(w * 0.62f, h * 0.52f)
          drawLimb(Offset(w * 0.24f, h * 0.82f), knee, bodyColor, strokeBody)
          drawLimb(knee, hip, bodyColor, strokeBody)
          drawLimb(hip, shoulder, primaryColor, strokeBody)
          drawHead(head, headR, bodyColor)
          drawLine(guideLine, Offset(w * 0.72f, h * 0.16f), shoulder, 4f)
          drawMotionArrow(Offset(w * 0.62f, h * 0.34f), Offset(w * 0.54f, h * 0.64f), accentColor)
        }
        ExercisePoseType.DUMBBELL_CURL -> {
          val foot = Offset(w * 0.46f, h * 0.83f)
          val hip = Offset(w * 0.46f, h * 0.56f)
          val shoulder = Offset(w * 0.46f, h * 0.32f)
          val elbow = Offset(w * 0.46f, h * 0.48f)
          val hand = Offset(w * 0.62f, h * 0.38f)
          val head = Offset(w * 0.46f, h * 0.21f)
          drawLimb(foot, hip, bodyColor, strokeBody)
          drawLimb(hip, shoulder, bodyColor, strokeBody)
          drawLimb(shoulder, elbow, primaryColor, strokeBody * 0.9f)
          drawLimb(elbow, hand, primaryColor, strokeBody * 0.9f)
          drawCircle(accentColor, radius = jointR * 1.3f, center = hand)
          drawHead(head, headR, bodyColor)
          drawMotionArrow(Offset(w * 0.68f, h * 0.56f), Offset(w * 0.68f, h * 0.36f), accentColor)
        }
        ExercisePoseType.BARBELL_SQUAT, ExercisePoseType.BARBELL_BENCH, ExercisePoseType.BARBELL_ROW -> {
          // Draw athlete + spotter/coach indicator in coral!
          val coachHead = Offset(w * 0.74f, h * 0.24f)
          val coachShoulder = Offset(w * 0.74f, h * 0.36f)
          val coachHip = Offset(w * 0.74f, h * 0.58f)
          val coachFoot = Offset(w * 0.74f, h * 0.83f)
          // Coach/spotter silhouette
          drawLimb(coachFoot, coachHip, accentColor.copy(alpha = 0.7f), strokeBody * 0.85f)
          drawLimb(coachHip, coachShoulder, accentColor.copy(alpha = 0.7f), strokeBody * 0.85f)
          drawLimb(coachShoulder, Offset(w * 0.58f, h * 0.44f), accentColor.copy(alpha = 0.7f), strokeBody * 0.7f)
          drawHead(coachHead, headR * 0.9f, accentColor.copy(alpha = 0.8f))

          if (poseType == ExercisePoseType.BARBELL_BENCH) {
            drawLine(guideLine, Offset(w * 0.16f, h * 0.66f), Offset(w * 0.56f, h * 0.66f), 9f)
            drawLimb(Offset(w * 0.22f, h * 0.62f), Offset(w * 0.48f, h * 0.62f), bodyColor, strokeBody)
            drawLimb(Offset(w * 0.48f, h * 0.62f), Offset(w * 0.54f, h * 0.82f), bodyColor, strokeBody)
            drawLimb(Offset(w * 0.44f, h * 0.62f), Offset(w * 0.44f, h * 0.36f), primaryColor, strokeBody)
            drawLine(primaryColor, Offset(w * 0.30f, h * 0.36f), Offset(w * 0.58f, h * 0.36f), 7f)
            drawHead(Offset(w * 0.22f, h * 0.56f), headR * 0.9f, bodyColor)
          } else {
            val foot = Offset(w * 0.36f, h * 0.83f)
            val knee = Offset(w * 0.46f, h * 0.64f)
            val hip = Offset(w * 0.30f, h * 0.58f)
            val shoulder = Offset(w * 0.40f, h * 0.36f)
            drawLimb(foot, knee, primaryColor, strokeBody)
            drawLimb(knee, hip, primaryColor, strokeBody)
            drawLimb(hip, shoulder, bodyColor, strokeBody)
            drawLine(primaryColor, Offset(w * 0.22f, h * 0.36f), Offset(w * 0.54f, h * 0.36f), 7f)
            drawHead(Offset(w * 0.42f, h * 0.25f), headR, bodyColor)
          }
        }
      }
    }
  }
}

private fun DrawScope.drawLimb(start: Offset, end: Offset, color: Color, width: Float) {
  drawLine(color = color, start = start, end = end, strokeWidth = width, cap = StrokeCap.Round)
}

private fun DrawScope.drawHead(center: Offset, radius: Float, color: Color) {
  drawCircle(color = color, radius = radius, center = center)
}

private fun DrawScope.drawJoint(center: Offset, radius: Float, color: Color) {
  drawCircle(color = color, radius = radius, center = center)
}

private fun DrawScope.drawMotionArrow(start: Offset, end: Offset, color: Color) {
  drawLine(color = color, start = start, end = end, strokeWidth = 5f, cap = StrokeCap.Round)
  drawCircle(color = color, radius = 6f, center = end)
}

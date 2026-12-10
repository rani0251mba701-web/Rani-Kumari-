package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.GoogleAuthHelper
import com.example.data.ProductCatalog
import com.example.model.Region
import com.example.model.TextileMotif
import com.example.ui.components.ProductArtwork
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepMaroonSoft
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorCrimsonSoft
import com.example.ui.theme.MutedCharcoalText
import com.example.ui.theme.MutedGoldSoft
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftCream
import com.example.ui.theme.WarmIvory

@Composable
fun AuthScreen(
  onAuthSuccess: () -> Unit,
  attemptSilentSignInOnStart: Boolean = true,
  onSignInClickOverride: ((onSuccess: () -> Unit, onError: (String) -> Unit, onCancel: () -> Unit) -> Unit)? = null,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var isLoading by remember { mutableStateOf(false) }
  var isCheckingSession by remember { mutableStateOf(attemptSilentSignInOnStart) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(attemptSilentSignInOnStart) {
    if (attemptSilentSignInOnStart) {
      GoogleAuthHelper.attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        scope = scope,
        onAuthSuccess = {
          isCheckingSession = false
          onAuthSuccess()
        },
        onUnauthenticated = { isCheckingSession = false },
      )
    }
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(colors = listOf(DeepMaroonSoft, WarmIvory, SoftCream))
        )
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 480.dp)
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      ProductArtwork(
        productName = "Riwaayat",
        region = Region.BIHAR,
        motif = TextileMotif.REGIONAL_FUSION,
        altText = "Riwaayat Indian heritage textile motif",
        showProductTitleOverlay = false,
        modifier = Modifier.size(116.dp),
      )

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = "Riwaayat",
          style = MaterialTheme.typography.displayLarge,
          color = DeepMaroon,
          modifier = Modifier.semantics { heading() }.testTag("auth_brand_title"),
        )
        Text(
          text = "Indian Heritage. Your Everyday Style.",
          style = MaterialTheme.typography.titleMedium,
          color = CharcoalText,
          textAlign = TextAlign.Center,
        )
      }

      Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ElevatedCardSurface),
        border = BorderStroke(1.dp, SoftBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text = "Welcome to Riwaayat",
            style = MaterialTheme.typography.headlineSmall,
            color = CharcoalText,
            textAlign = TextAlign.Center,
          )
          Text(
            text =
              "Sign in with your Google account to explore curated regional Indian fashion, discover craft-inspired stories, and prepare order enquiries.",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedCharcoalText,
            textAlign = TextAlign.Center,
          )

          if (isCheckingSession) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.padding(vertical = 8.dp),
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = DeepMaroon,
                strokeWidth = 2.dp,
              )
              Text(
                text = "Checking existing Google session...",
                style = MaterialTheme.typography.bodySmall,
                color = MutedCharcoalText,
              )
            }
          }

          Button(
            onClick = {
              errorMessage = null
              isLoading = true
              val handleSuccess = {
                isLoading = false
                onAuthSuccess()
              }
              val handleError: (String) -> Unit = { msg ->
                isLoading = false
                errorMessage = msg
              }
              val handleCancel = {
                isLoading = false
                errorMessage = "Sign-in was cancelled. Tap below to choose a Google account."
              }

              if (onSignInClickOverride != null) {
                onSignInClickOverride(handleSuccess, handleError, handleCancel)
              } else {
                GoogleAuthHelper.onGoogleSignInClicked(
                  context = context,
                  credentialManager = credentialManager,
                  scope = scope,
                  onAuthSuccess = handleSuccess,
                  onAuthError = handleError,
                  onAuthCancelled = handleCancel,
                )
              }
            },
            enabled = !isLoading,
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = DeepMaroon,
                contentColor = WarmIvory,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("google_sign_in_button"),
          ) {
            if (isLoading) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = WarmIvory,
                strokeWidth = 2.dp,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text("Signing in...")
            } else {
              Icon(
                imageVector = Icons.Outlined.AccountCircle,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text("Sign in with Google")
            }
          }

          if (errorMessage != null) {
            Surface(
              color = ErrorCrimsonSoft,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, ErrorCrimson),
              modifier =
                Modifier.fillMaxWidth()
                  .semantics { liveRegion = LiveRegionMode.Polite }
                  .testTag("auth_error_banner"),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Outlined.ErrorOutline,
                  contentDescription = null,
                  tint = ErrorCrimson,
                )
                Text(
                  text = errorMessage!!,
                  style = MaterialTheme.typography.bodySmall,
                  color = ErrorCrimson,
                )
              }
            }
          }
        }
      }

      Surface(
        color = MutedGoldSoft,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SoftBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = ProductCatalog.SITEWIDE_PROTOTYPE_NOTICE,
          style = MaterialTheme.typography.labelMedium,
          color = CharcoalText,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
      }

      Spacer(modifier = Modifier.height(4.dp))
    }
  }
}

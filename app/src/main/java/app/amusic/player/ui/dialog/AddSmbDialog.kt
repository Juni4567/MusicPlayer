package app.amusic.player.ui.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.amusic.player.R
import app.amusic.player.data.db.room.entity.Smb
import app.amusic.player.ui.widget.common.EditField
import app.amusic.player.viewmodel.SmbViewModel

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AddSmbDialog(
  vm: SmbViewModel = viewModel(),
  onPositive: (String, String, String, String, String, String, Smb?) -> Unit
) {
  val state by vm.addSmbState.collectAsStateWithLifecycle()

  val alias = state.alias
  val domain = state.domain
  val account = state.account
  val pwd = state.pwd
  val server = state.server
  val share = state.share

  fun reset() {
    vm.updateAddSmbState("", "", "", "", "", "")
  }

  NormalDialog(
    dialogState = state.dialogState,
    onDismissRequest = {
      reset()
    },
    titleRes = R.string.smb, // Need to make sure this string exists, or use string resource for "SMB"
    positiveRes = if (state.editSmb == null) R.string.add else R.string.update,
    onPositive = {
      reset()
      onPositive(alias, domain, account, pwd, server, share, state.editSmb)
    },
    negativeRes = null,
    custom = {
      Column {
        EditField(alias, R.string.alias, isError = alias.isEmpty()) {
          vm.updateAddSmbState(alias = it)
        }
        EditField(server, R.string.webdav_hint_server, isError = server.isEmpty()) {
          vm.updateAddSmbState(server = it)
        }
        EditField(share, R.string.share, isError = share.isEmpty()) {
          vm.updateAddSmbState(share = it)
        }
        EditField(domain, R.string.domain, isError = false) {
          vm.updateAddSmbState(domain = it)
        }
        EditField(
          account,
          R.string.account,
          isError = account.isEmpty(),
          contentType = ContentType.Username
        ) {
          vm.updateAddSmbState(account = it)
        }
        EditField(
          pwd,
          R.string.pwd,
          isError = pwd.isEmpty(),
          contentType = ContentType.Password,
          keyboardType = KeyboardType.Password,
          visualTransformation = PasswordVisualTransformation()
        ) {
          vm.updateAddSmbState(pwd = it)
        }
      }
    }
  )
}

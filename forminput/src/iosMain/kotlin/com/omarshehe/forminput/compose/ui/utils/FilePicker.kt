package com.omarshehe.forminput.compose.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.omarshehe.forminput.compose.resources.Res
import com.omarshehe.forminput.compose.resources.error_file_unreadable
import com.omarshehe.forminput.compose.ui.FormInputStrings
import com.omarshehe.forminput.compose.ui.formInputString
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UniformTypeIdentifiers.UTType
import platform.UniformTypeIdentifiers.UTTypeItem
import platform.darwin.NSObject

/**
 * Opens the system document picker. The picked file is copied into the app's temporary folder, so its path can be read after the
 * picker has closed.
 */
@Composable
public actual fun FilePicker(
    show: Boolean,
    extensions: List<String>,
    onFileSelected: (path: String?, name: String?, size: Long?, error: String?) -> Unit,
) {
    val currentOnFileSelected by rememberUpdatedState(onFileSelected)
    val unreadable = formInputString(FormInputStrings::fileUnreadable, Res.string.error_file_unreadable)
    val currentUnreadable by rememberUpdatedState(unreadable)
    // The picker holds its delegate weakly, so it is remembered here.
    val delegate = remember {
        DocumentPickerDelegate { url ->
            if (url == null) {
                currentOnFileSelected(null, null, null, null)
                return@DocumentPickerDelegate
            }
            // The system removes its own copy once the picker is gone, long before a form is saved.
            val path = keepCopy(url)
            if (path == null) {
                currentOnFileSelected(null, null, null, currentUnreadable)
            } else {
                currentOnFileSelected(path, url.lastPathComponent, fileSize(path), null)
            }
        }
    }

    LaunchedEffect(show) {
        if (!show) return@LaunchedEffect
        val presenter = topViewController()
        if (presenter == null) {
            currentOnFileSelected(null, null, null, null)
            return@LaunchedEffect
        }
        // Nothing was asked for, or iOS knows none of it: offer every file rather than a picker that cannot pick the type.
        val types = extensions
            .mapNotNull { UTType.typeWithFilenameExtension(it.trimStart('.').lowercase()) }
            .distinct()
            .ifEmpty { listOf(UTTypeItem) }
        val picker = UIDocumentPickerViewController(forOpeningContentTypes = types, asCopy = true)
        picker.delegate = delegate
        presenter.presentViewController(picker, animated = true, completion = null)
    }
}

private class DocumentPickerDelegate(private val onPicked: (NSURL?) -> Unit) : NSObject(), UIDocumentPickerDelegateProtocol {
    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        onPicked(didPickDocumentsAtURLs.firstOrNull() as? NSURL)
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        onPicked(null)
    }
}

private fun topViewController(): UIViewController? {
    val window = UIApplication.sharedApplication.windows.filterIsInstance<UIWindow>().firstOrNull { it.isKeyWindow() }
    var current = window?.rootViewController
    while (current?.presentedViewController != null) current = current.presentedViewController
    return current
}

/** A copy of [url] that stays until iOS empties the temporary folder; each pick has its own folder, so names never collide. */
@OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
private fun keepCopy(url: NSURL): String? {
    val source = url.path ?: return null
    val name = url.lastPathComponent ?: return null
    val folder = NSTemporaryDirectory() + "forminput-picked/" + NSUUID().UUIDString
    val files = NSFileManager.defaultManager
    if (!files.createDirectoryAtPath(folder, withIntermediateDirectories = true, attributes = null, error = null)) return null
    val target = "$folder/$name"
    return target.takeIf { files.copyItemAtPath(source, toPath = target, error = null) }
}

@kotlinx.cinterop.ExperimentalForeignApi
private fun attributesOf(path: String): Map<Any?, *>? = NSFileManager.defaultManager.attributesOfItemAtPath(path, error = null)

@OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
private fun fileSize(path: String): Long? = (attributesOf(path)?.get(NSFileSize) as? Number)?.toLong()

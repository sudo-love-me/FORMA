package org.forma.prototype.android;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.forma.prototype.BoundedModelStager;
import org.forma.prototype.GgufMetadataReader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

/** Standalone SAF import/metadata prototype. No model inference or network access is present. */
public final class PrototypeActivity extends Activity {
    private static final int REQUEST_MODEL = 4107;
    private static final long MAX_MODEL_BYTES = 1_500_000_000L;

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final AtomicReference<InputStream> activeInput = new AtomicReference<>();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private volatile boolean activityDestroyed;
    private Future<?> activeTask;
    private TextView status;
    private Button chooseButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 40, 32, 32);

        TextView title = new TextView(this);
        title.setText("FORMA Local AI Prototype");
        title.setTextSize(24);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView description = new TextView(this);
        description.setText("Import a local GGUF model for bounded metadata inspection. "
                + "This prototype does not load a model or run inference.");
        description.setTextSize(16);
        root.addView(description);

        chooseButton = new Button(this);
        chooseButton.setText("Choose GGUF model");
        chooseButton.setOnClickListener(view -> openModelPicker());
        root.addView(chooseButton);

        status = new TextView(this);
        status.setText("No model selected.");
        status.setTextSize(16);
        root.addView(status);
        setContentView(root);
    }

    private void openModelPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        try {
            startActivityForResult(intent, REQUEST_MODEL);
        } catch (RuntimeException unavailable) {
            status.setText("The system file picker is unavailable. Try again later.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_MODEL || resultCode != RESULT_OK
                || data == null || data.getData() == null) return;

        Uri selectedUri = data.getData();
        chooseButton.setEnabled(false);
        status.setText("Importing and validating the selected model…");
        activeTask = worker.submit(() -> importAndInspect(selectedUri));
    }

    private void importAndInspect(Uri selectedUri) {
        InputStream input = null;
        Path stagedPath = null;
        try {
            input = getContentResolver().openInputStream(selectedUri);
            if (input == null) throw new IOException("Selected document cannot be opened.");
            activeInput.set(input);
            if (Thread.currentThread().isInterrupted() || activityDestroyed) {
                throw new IOException("Import was cancelled.");
            }

            Path modelDirectory = getFilesDir().toPath().resolve("prototype-models");
            BoundedModelStager.ModelArtifact artifact =
                    new BoundedModelStager(MAX_MODEL_BYTES).stage(input, modelDirectory);
            stagedPath = artifact.path();
            GgufMetadataReader.Metadata metadata =
                    new GgufMetadataReader().read(stagedPath);

            String summary = "Import complete\n"
                    + "Architecture: " + safeDisplay(metadata.architecture()) + "\n"
                    + "Model: " + safeDisplay(metadata.name()) + "\n"
                    + "GGUF version: " + metadata.version() + "\n"
                    + "Tensors: " + metadata.tensorCount() + "\n"
                    + "Metadata entries: " + metadata.metadataCount() + "\n"
                    + "Context length: " + (metadata.contextLength() < 0
                        ? "Not declared" : metadata.contextLength()) + "\n"
                    + "File size: " + artifact.sizeBytes() + " bytes\n"
                    + "SHA-256: " + artifact.sha256() + "\n\n"
                    + "Metadata validated. Native loading and inference are not implemented.";
            postStatus(summary);
            stagedPath = null;
        } catch (IOException | RuntimeException failure) {
            if (stagedPath != null) {
                try { Files.deleteIfExists(stagedPath); } catch (IOException ignored) {
                    // The import remains failed; a later storage cleanup can retry.
                }
            }
            postStatus("Import failed safely. Check that the selected file is a supported, "
                    + "complete GGUF model and that device storage is available.");
        } finally {
            if (input != null) {
                try { input.close(); } catch (IOException ignored) {
                    // Closing a provider stream is best-effort during cancellation.
                }
            }
            activeInput.compareAndSet(input, null);
            mainHandler.post(() -> {
                if (!activityDestroyed) chooseButton.setEnabled(true);
            });
        }
    }

    private static String safeDisplay(String value) {
        if (value == null || value.isBlank()) return "Not declared";
        StringBuilder safe = new StringBuilder();
        for (int i = 0; i < value.length() && safe.length() < 120; i++) {
            char c = value.charAt(i);
            if (!Character.isISOControl(c)) safe.append(c);
        }
        return safe.length() == 0 ? "Not declared" : safe.toString();
    }

    private void postStatus(String value) {
        mainHandler.post(() -> {
            if (!activityDestroyed) status.setText(value);
        });
    }

    @Override
    protected void onDestroy() {
        activityDestroyed = true;
        InputStream input = activeInput.getAndSet(null);
        if (input != null) {
            try { input.close(); } catch (IOException ignored) {
                // Closing the active provider stream is best-effort cancellation.
            }
        }
        if (activeTask != null) activeTask.cancel(true);
        worker.shutdownNow();
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
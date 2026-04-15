package com.jazzdev.myapplication;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import dev.romainguy.kotlin.math.Float3;
import io.github.sceneview.SceneView;
import io.github.sceneview.node.ViewNode;
import io.github.sceneview.environment.HDRLoaderKt;
import com.google.android.filament.utils.HDRLoader;

import java.util.ArrayList;
import java.util.List;

import io.github.sceneview.node.Node;

public class MainActivity extends AppCompatActivity {

    private SceneView sceneView;
    private final List<Node> hotspotNodes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sceneView.setArEnabled(false);
        sceneView = findViewById(R.id.sceneView);

        // Required for lifecycle management in SceneView 0.10.0
        getLifecycle().addObserver(sceneView);

        // Start with the initial room
        loadRoom("room_1.jpg");
    }

    private void loadRoom(String imagePath) {
        // Clear previous hotspots
        for (Node node : hotspotNodes) {
            sceneView.removeChild(node);
            node.destroy();
        }
        hotspotNodes.clear();

        // Load 360 Panorama as Environment and Skybox
        // In SceneView 0.10.0 Java, we use HDRLoader.INSTANCE and HDRLoaderKt
        HDRLoaderKt.loadEnvironmentAsync(
                HDRLoader.INSTANCE,
                this,
                sceneView.getCoroutineScope(),
                imagePath,
                true,
                true,
                environment -> {
                    if (environment != null) {
                        // Gunakan runOnUiThread agar UI me-refresh
                        runOnUiThread(() -> {
                            sceneView.setEnvironment(environment);
//                            sceneView.setSkybox(environment);

                            // TRICK: Pancing frame buffer dengan sedikit geser kamera
                            sceneView.getCameraNode().setWorldPosition(new Float3(0.0f, 0.0f, 0.0f));
                        });
                    }
                    return null;
                }
        );

        // Add hotspots based on the room context
        if (imagePath.contains("room_1")) {
            addHotspot(R.raw.door, new Float3(3.0f, 0.0f, -5.0f), () -> loadRoom("raw/room_2.jpg"));
            addHotspot(R.raw.info, new Float3(-3.0f, 1.0f, -5.0f), () -> showInfo("Welcome to Stasiun Bandung Main Hall."));
        } else if (imagePath.contains("room_2")) {
            addHotspot(R.raw.door, new Float3(-4.0f, 0.0f, 5.0f), () -> loadRoom("raw/room_1.jpg"));
            addHotspot(R.raw.door, new Float3(4.0f, 0.0f, -5.0f), () -> loadRoom("raw/room_3.jpg"));
        } else if (imagePath.contains("room_3")) {
            addHotspot(R.raw.door, new Float3(0.0f, 0.0f, 6.0f), () -> loadRoom("raw/room_2.jpg"));
        }
    }

    private void addHotspot(int iconResId, Float3 position, Runnable onClickAction) {
        // Create a ViewNode using the engine from SceneView
        ViewNode hotspotNode = new ViewNode(sceneView.getEngine());

        // Add to scene and track it
        sceneView.addChild(hotspotNode);
        hotspotNodes.add(hotspotNode);

        // Set 3D position
        hotspotNode.setPosition(position);

        // Load the view from layout XML
        // Discovery showed signature: loadView(context, lifecycle, resId, onError, onLoaded)
        hotspotNode.loadView(
                this,
                getLifecycle(),
                R.layout.layout_hotspot,
                (exception) -> {
                    // Log or handle error if needed
                    return null;
                },
                (instance, view) -> {
                    // onLoaded
                    ImageView imageView = view.findViewById(R.id.hotspot_image);
                    if (imageView != null) {
                        imageView.setImageResource(iconResId);
                    }
                    view.setOnClickListener(v -> onClickAction.run());
                    return null;
                }
        );
    }

    private void showInfo(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Information")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}
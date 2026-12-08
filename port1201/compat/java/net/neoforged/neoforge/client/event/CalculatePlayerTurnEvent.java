package net.neoforged.neoforge.client.event;

import net.minecraftforge.eventbus.api.Event;

// Port 1.20.1: não existe no Forge. Disparado pelo mixin port.mixin.MouseHandlerTurnMixin antes de virar o jogador.
public class CalculatePlayerTurnEvent extends Event {
    private double mouseSensitivity;
    private boolean cinematicCameraEnabled;

    public CalculatePlayerTurnEvent(double mouseSensitivity, boolean cinematicCameraEnabled) {
        this.mouseSensitivity = mouseSensitivity;
        this.cinematicCameraEnabled = cinematicCameraEnabled;
    }

    public double getMouseSensitivity() {
        return mouseSensitivity;
    }

    public void setMouseSensitivity(double v) {
        this.mouseSensitivity = v;
    }

    public boolean getCinematicCameraEnabled() {
        return cinematicCameraEnabled;
    }

    public void setCinematicCameraEnabled(boolean v) {
        this.cinematicCameraEnabled = v;
    }
}

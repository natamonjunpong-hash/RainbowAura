package com.example.rainbowaura;

import net.minecraftforge.fml.common.Mod;

@Mod(RainbowAuraMod.MODID)
public class RainbowAuraMod {
    public static final String MODID = "rainbowaura";

    public RainbowAuraMod() {
        NetworkHandler.register();
    }
}

package com.wardenbreaksout;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(WardenBreaksOut.MOD_ID)
public class WardenBreaksOut {

    public static final String MOD_ID = "wardenbreaksout";

    public WardenBreaksOut() {
        MinecraftForge.EVENT_BUS.register(new WardenEvents());
    }
}

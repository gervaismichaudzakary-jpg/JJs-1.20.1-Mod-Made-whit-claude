package com.jjs.mod;

import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** The roster. Slots: Z, X, C, V, R (ultimate), B (domain / special). Costs are cursed energy, cooldowns in ticks. */
public final class Techniques {
    private Techniques() {}

    private static Move m(String name, int cost, int cd, Anim anim, int animTicks, Predicate<ServerPlayer> action) {
        return new Move(name, cost, cd, anim, animTicks, action);
    }

    public static final Technique[] ALL = {
            new Technique("gojo", "Satoru Gojo", "Limitless / Six Eyes", 0x6FB7FF, 150, 2.0f,
                    m("Blue", 14, 120, Anim.PUNCH, 14, Abilities::gojoBlue),
                    m("Red", 18, 140, Anim.BEAM, 16, Abilities::gojoRed),
                    m("Infinity", 20, 260, Anim.GUARD, 24, Abilities::gojoInfinity),
                    m("Blink", 8, 60, Anim.DASH, 8, Abilities::gojoBlink),
                    m("Hollow Purple", 70, 1200, Anim.CHARGE, 54, Abilities::gojoPurple),
                    m("Unlimited Void", 95, 2400, Anim.DOMAIN, 44, Abilities::gojoVoid)),

            new Technique("sukuna", "Ryomen Sukuna", "Dismantle / Cleave", 0xD2193C, 150, 1.5f,
                    m("Dismantle", 12, 100, Anim.SLASH, 18, Abilities::sukunaDismantle),
                    m("Cleave", 18, 160, Anim.SLASH, 12, Abilities::sukunaCleave),
                    m("Fuga", 40, 400, Anim.BEAM, 28, Abilities::sukunaFuga),
                    m("Spiderweb Dash", 10, 80, Anim.DASH, 10, Abilities::sukunaDash),
                    m("World Cutting Slash", 65, 1100, Anim.SLASH, 24, Abilities::sukunaWorld),
                    m("Malevolent Shrine", 90, 2400, Anim.DOMAIN, 44, Abilities::sukunaShrine)),

            new Technique("itadori", "Yuji Itadori", "Black Flash / Divergent Fist", 0xFF8A3D, 100, 1.3f,
                    m("Divergent Fist", 12, 100, Anim.PUNCH, 14, Abilities::itadoriDivergent),
                    m("Black Flash", 25, 220, Anim.PUNCH, 10, Abilities::itadoriBlackFlash),
                    m("Manji Kick", 14, 120, Anim.SPIN, 14, Abilities::itadoriKick),
                    m("Cursed Leap", 10, 100, Anim.LEAP, 18, Abilities::itadoriLeap),
                    m("Black Flash Barrage", 55, 1000, Anim.PUNCH, 44, Abilities::itadoriBarrage),
                    m("Black Flash Zone", 40, 1200, Anim.STOMP, 20, Abilities::itadoriZone)),

            new Technique("megumi", "Megumi Fushiguro", "Ten Shadows", 0x5A4FCF, 110, 1.0f,
                    m("Divine Dogs", 20, 300, Anim.CLAP, 16, Abilities::megumiDogs),
                    m("Nue", 18, 160, Anim.BEAM, 14, Abilities::megumiNue),
                    m("Toad Tongue", 10, 100, Anim.PUNCH, 10, Abilities::megumiToad),
                    m("Shadow Step", 12, 100, Anim.DASH, 8, Abilities::megumiStep),
                    m("Mahoraga", 60, 1500, Anim.DOMAIN, 40, Abilities::megumiMahoraga),
                    m("Chimera Shadow Garden", 85, 2400, Anim.DOMAIN, 40, Abilities::megumiGarden)),

            new Technique("nanami", "Kento Nanami", "Ratio Technique", 0xE0C060, 100, 1.2f,
                    m("7:3 Ratio", 12, 90, Anim.SLASH, 12, Abilities::nanamiRatio),
                    m("Collapse", 20, 200, Anim.STOMP, 16, Abilities::nanamiCollapse),
                    m("Cleaver Slash", 14, 120, Anim.SLASH, 14, Abilities::nanamiCleaver),
                    m("Overtime Dash", 8, 70, Anim.DASH, 8, Abilities::nanamiDash),
                    m("Bloodthirsty Overtime", 55, 1000, Anim.DASH, 40, Abilities::nanamiUlt),
                    m("Overtime", 35, 900, Anim.GUARD, 20, Abilities::nanamiOvertime)),

            new Technique("toji", "Toji Fushiguro", "Heavenly Restriction (no cursed energy)", 0x4C8C5C, 0, 0f,
                    m("Inverted Spear", 0, 160, Anim.PUNCH, 12, Abilities::tojiSpear),
                    m("Playful Cloud Strike", 0, 140, Anim.SPIN, 14, Abilities::tojiCloud),
                    m("Chain", 0, 120, Anim.PUNCH, 10, Abilities::tojiChain),
                    m("Shadow Dash", 0, 80, Anim.DASH, 10, Abilities::tojiDash),
                    m("Heavenly Barrage", 0, 900, Anim.SPIN, 70, Abilities::tojiBarrage),
                    m("Awakening", 0, 1800, Anim.STOMP, 20, Abilities::tojiAwakening)),

            new Technique("todo", "Aoi Todo", "Boogie Woogie", 0xB06A3C, 100, 1.2f,
                    m("Boogie Woogie", 8, 80, Anim.CLAP, 8, Abilities::todoSwap),
                    m("Clap Stun", 14, 160, Anim.CLAP, 10, Abilities::todoClap),
                    m("Brotherly Dash", 10, 90, Anim.DASH, 10, Abilities::todoDash),
                    m("Rock Throw", 12, 100, Anim.PUNCH, 12, Abilities::todoRock),
                    m("Black Flash Rush", 55, 1000, Anim.SPIN, 40, Abilities::todoRush),
                    m("Mass Swap", 50, 900, Anim.CLAP, 14, Abilities::todoSwapAll)),

            new Technique("hakari", "Kinji Hakari", "Private Pure Love Train", 0xFFD23C, 120, 1.3f,
                    m("Rough Energy", 12, 100, Anim.BEAM, 14, Abilities::hakariBlast),
                    m("Barrage", 16, 140, Anim.PUNCH, 22, Abilities::hakariBarrage),
                    m("Pachinko Dash", 10, 90, Anim.DASH, 10, Abilities::hakariDash),
                    m("Roulette Spin", 15, 300, Anim.HEAL, 24, Abilities::hakariRoulette),
                    m("Jackpot Punch", 60, 1100, Anim.CHARGE, 16, Abilities::hakariJackpot),
                    m("Idle Death Gamble", 90, 2400, Anim.DOMAIN, 44, Abilities::hakariGamble)),

            new Technique("choso", "Choso", "Blood Manipulation", 0xA01830, 110, 1.2f,
                    m("Piercing Blood", 12, 100, Anim.BEAM, 12, Abilities2::chosoPiercing),
                    m("Flowing Red Scale", 20, 300, Anim.GUARD, 20, Abilities2::chosoScale),
                    m("Supernova", 22, 200, Anim.PUNCH, 14, Abilities2::chosoSupernova),
                    m("Blood Dash", 10, 80, Anim.DASH, 10, Abilities2::chosoDash),
                    m("Convergence", 60, 1100, Anim.CHARGE, 24, Abilities2::chosoConvergence),
                    m("Blood Storm", 55, 1200, Anim.STOMP, 20, Abilities2::chosoStorm)),

            new Technique("yuta", "Yuta Okkotsu", "Rika / Copy", 0xDDE8FF, 200, 2.0f,
                    m("Katana Slash", 12, 90, Anim.SLASH, 14, Abilities2::yutaSlash),
                    m("Cursed Speech", 25, 260, Anim.CLAP, 14, Abilities2::yutaSpeech),
                    m("Rika Beam", 30, 260, Anim.BEAM, 18, Abilities2::yutaRikaBeam),
                    m("Copy: Blink", 8, 60, Anim.DASH, 8, Abilities2::yutaBlink),
                    m("Rika: Full Manifestation", 70, 1500, Anim.DOMAIN, 40, Abilities2::yutaRika),
                    m("Authentic Mutual Love", 100, 2400, Anim.DOMAIN, 44, Abilities2::yutaLove)),

            new Technique("jogo", "Jogo", "Disaster Flames", 0xFF5A1E, 140, 1.3f,
                    m("Ember Insects", 14, 100, Anim.BEAM, 14, Abilities2::jogoEmbers),
                    m("Disaster Flames", 20, 160, Anim.STOMP, 14, Abilities2::jogoPillar),
                    m("Volcanic Burst", 18, 200, Anim.STOMP, 12, Abilities2::jogoBurst),
                    m("Flame Dash", 10, 80, Anim.DASH, 10, Abilities2::jogoDash),
                    m("Maximum: Meteor", 75, 1400, Anim.CHARGE, 40, Abilities2::jogoMeteor),
                    m("Coffin of the Iron Mountain", 90, 2400, Anim.DOMAIN, 44, Abilities2::jogoCoffin)),

            new Technique("higuruma", "Hiromi Higuruma", "Judgeman", 0xB0B0C8, 110, 1.2f,
                    m("Gavel Strike", 12, 100, Anim.PUNCH, 12, Abilities2::higurumaGavel),
                    m("Confiscation", 18, 220, Anim.CLAP, 12, Abilities2::higurumaConfiscate),
                    m("Executioner's Sword", 20, 160, Anim.SLASH, 12, Abilities2::higurumaSword),
                    m("Verdict Step", 8, 70, Anim.DASH, 8, Abilities2::higurumaStep),
                    m("Death Penalty", 60, 1200, Anim.CHARGE, 26, Abilities2::higurumaPenalty),
                    m("Deadly Sentencing", 90, 2400, Anim.DOMAIN, 44, Abilities2::higurumaSentence)),
    };

    public static Technique get(int i) {
        return i >= 0 && i < ALL.length ? ALL[i] : null;
    }

    public static int indexOf(String id) {
        for (int i = 0; i < ALL.length; i++) if (ALL[i].id.equalsIgnoreCase(id)) return i;
        return -1;
    }

    public static List<String> ids() {
        List<String> l = new ArrayList<>();
        for (Technique t : ALL) l.add(t.id);
        return l;
    }
}

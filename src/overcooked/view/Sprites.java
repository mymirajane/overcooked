package overcooked.view;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

import overcooked.view.pixel.Sprite;

/** Central repository of all pixel-art sprites in the game. */
final class Sprites {

    // ---------- Ingredients ----------

    static final Sprite LETTUCE = Sprite.of(
            "....kkkk....",
            "..kkellekk..",
            ".kelllellek.",
            ".keleeleelk.",
            "kellllllllek",
            "keleellleelk",
            "kEllEelleElk",
            "kEellllllEEk",
            ".kEeelleeEk.",
            "..kkEEEEkk..",
            "....kkkk....");

    static final Sprite LETTUCE_CHOPPED = Sprite.of(
            "..kk....kk..",
            ".klek..keek.",
            ".keek.kllek.",
            "..kkkkkeekk.",
            ".kllek.kkllk",
            "kleelkkleEek",
            ".kEEk.keeEk.",
            "..kk...kkk..");

    static final Sprite TOMATO = Sprite.of(
            ".....kk.....",
            "...kkEEkk...",
            "..keEeeEek..",
            ".krkEeeEkrk.",
            "krwwrEErrrrk",
            "krwrrrrrrrrk",
            "krrrrrrrrrRk",
            "kRrrrrrrrRRk",
            ".kRRrrrRRRk.",
            "..kkRRRRkk..",
            "....kkkk....");

    static final Sprite TOMATO_CHOPPED = Sprite.of(
            "...kkkk.....",
            "..krrrrk....",
            ".krpypprk...",
            ".krppyprkk..",
            ".krypppkrrk.",
            "..krrrkrpprk",
            "...kkkrpypRk",
            ".....krppyRk",
            "......kRRRk.",
            ".......kkk..");

    static final Sprite BREAD = Sprite.of(
            "....kkkkkk....",
            "..kkttTtttkk..",
            ".kttTwttttwtk.",
            "kttttttwtttttk",
            "kttwtttttttwtk",
            "kbbbbbbbbbbbbk",
            "kTTTTTTTTTTTTk",
            "kttttttttttttk",
            ".kbbbbbbbbbbk.",
            "..kkkkkkkkkk..");

    static final Sprite MEAT = Sprite.of(
            "....kkkkk...",
            "..kkppppprk.",
            ".kppwppppprk",
            "kppwwppwpprk",
            "kpppppwwpprk",
            "kpppwppppprk",
            "krppwwpprrRk",
            ".krrpppprRk.",
            "..kRRRRRRk..",
            "...kkkkkk...");

    static final Sprite MEAT_CHOPPED = Sprite.of(
            "...kkkkkk...",
            ".kkrprrprkk.",
            "krpprrprpprk",
            "krrrprrrrprk",
            "kprprrpprrrk",
            "kRrrrprrrrRk",
            ".kRRrrrrRRk.",
            "..kkkkkkkk..");

    static final Sprite MEAT_COOKED = Sprite.of(
            "...kkkkkk...",
            ".kkbbbbbbkk.",
            "kbbBbbBbbBbk",
            "kbBbbBbbBbbk",
            "kBbbBbbBbbbk",
            "kbbbbbbbbbBk",
            ".kBBbbbbBBk.",
            "..kkkkkkkk..");

    static final Sprite MEAT_BURNT = Sprite.of(
            "...kkkkkk...",
            ".kkxxxxXxkk.",
            "kxxXxxGxxxXk",
            "kxXxxxxXxxxk",
            "kxxxGxxxxGxk",
            "kXxxxxXxxxXk",
            ".kXXxxxxXXk.",
            "..kkkkkkkk..");

    /** Cheese wedge sprite (TV3 - Day 4). */
    static final Sprite CHEESE = Sprite.of(
            "......kk....",
            "....kkyyk...",
            "..kkyyTyykk.",
            ".kyyyyyyYyyk",
            "kyyTyyyyyYyk",
            "kyyyyyyTyyYk",
            ".kYYYYYYYYk.",
            "..kkkkkkkk..");

    // ---------- Plates and Burger Layers ----------

    static final Sprite PLATE = Sprite.of(
            ".....kkkkkkkk.....",
            "..kkkwwwwwwwwkkk..",
            ".kwwwgggggggwwwwk.",
            "kwwggwwwwwwwwggwwk",
            "kwgwwwwwwwwwwwwgwk",
            "kwwggwwwwwwwwggwwk",
            ".kwwwgggggggggwwk.",
            "..kkgwwwwwwwwgkk..",
            "....kkkkkkkkkk....");

    static final Sprite BUN_TOP = Sprite.of(
            "...kkkkkk...",
            ".kktTwttwkk.",
            "kttwttttwttk",
            "kttttwtttttk",
            "kbbbbbbbbbbk");

    static final Sprite LAYER_TOMATO = Sprite.of(
            "krrrprrprrrk",
            ".kRRRRRRRRk.");

    static final Sprite LAYER_LETTUCE = Sprite.of(
            "kllellellelk",
            ".kekkeekkek.");

    static final Sprite LAYER_PATTY = Sprite.of(
            "kbbBbbBbbBbk",
            "kBBBBBBBBBBk");

    static final Sprite LAYER_CHEESE = Sprite.of(
            "kyyyyyyyyyyk",
            ".kYYkYYkYYk.");

    static final Sprite BUN_BOTTOM = Sprite.of(
            "kttttttttttk",
            ".kbbbbbbbbk.",
            "..kkkkkkkk..");

    // ---------- Mini Icons & HUD Badges ----------

    static final Sprite MINI_LETTUCE = Sprite.of(
            ".kkkkk.",
            "klelelk",
            "kellelk",
            "klleelk",
            ".keEek.",
            "..kkk..");

    static final Sprite MINI_TOMATO = Sprite.of(
            "..kEk..",
            ".kEEEk.",
            "krwrrrk",
            "krrrrrk",
            ".krrRk.",
            "..kkk..");

    static final Sprite MINI_BREAD = Sprite.of(
            "..kkk..",
            ".ktttk.",
            "ktwtwtk",
            "kbbbbbk",
            "kTTTTTk",
            ".kkkkk.");

    static final Sprite MINI_MEAT = Sprite.of(
            "..kkk..",
            ".kbbbk.",
            "kbBbBbk",
            "kBbBbbk",
            ".kbbbk.",
            "..kkk..");

    static final Sprite MINI_CHEESE = Sprite.of(
            "...kk..",
            ".kkyyk.",
            "kyyTyyk",
            "kyyyyYk",
            ".kYYYk.",
            "..kkk..");

    static final Sprite KNIFE_ICON = Sprite.of(
            "....gg",
            "...ggg",
            "..ggg.",
            ".Bg...",
            "BB....");

    static final Sprite FLAME_ICON = Sprite.of(
            "..r..",
            ".rr..",
            ".ror.",
            "royor",
            ".ryr.");

    static final Sprite KNIFE = Sprite.of(
            ".kk.",
            "kwgk",
            "kwgk",
            "kwgk",
            "kwgk",
            "kwgk",
            "kkkk",
            "kBBk",
            "kbBk",
            "kBBk",
            ".kk.");

    static final Sprite TRASH = Sprite.of(
            ".....kkkk.....",
            ".kkkkkGGkkkkk.",
            "kggggggggggggk",
            "kkkkkkkkkkkkkk",
            ".kGgGGgGGgGGk.",
            ".kGgGGgGGgGGk.",
            ".kGgGGgGGgGGk.",
            ".kGgGGgGGgGGk.",
            ".kGgGGgGGgGGk.",
            ".kGgGGgGGgGGk.",
            "..kGGGGGGGGk..",
            "..kkkkkkkkkk..");

    /** Fire hazard sprite when a stove catches fire (TV3 - Day 5). */
    static final Sprite FIRE = Sprite.of(
            ".....kk.....",
            "....kyyk....",
            "...kyyyyk...",
            "..kyyooyyk..",
            ".kyyooooyyk.",
            "kroooooooork",
            ".krrrrrrrrk.",
            "..kkkkkkkk..");

    /** Fire extinguisher item sprite (TV3 - Day 5). */
    static final Sprite EXTINGUISHER = Sprite.of(
            "...kkkkkk...",
            "..kggggggk..",
            "....krrk....",
            "...krrrrk...",
            "..krrwrrrk..",
            "..krrrrrrk..",
            "..krrRrrRk..",
            "...kkkkkk...");

    static final Sprite BELL = Sprite.of(
            "...kk...",
            "..kyyk..",
            ".kywyyk.",
            ".kywyYk.",
            "kyyyyyYk",
            "kYYYYYYk",
            "kkkkkkkk");

    static final Sprite WARNING = Sprite.of(
            ".kkkkk.",
            "krrwrrk",
            "krrwrrk",
            "krrwrrk",
            "krrwrrk",
            "krrrrrk",
            "krrwrrk",
            "krrrrrk",
            ".kkkkk.");

    static final Sprite CHECK = Sprite.of(
            ".kkkkkkk.",
            "keeeeeeek",
            "keeeeeewk",
            "keeeeewek",
            "keweeweek",
            "keewweeek",
            "keeeeeeek",
            ".kkkkkkk.");

    static final Sprite COIN = Sprite.of(
            "..kkkk..",
            ".kyyyyk.",
            "kyywyyYk",
            "kywyyyYk",
            "kywyyyYk",
            "kyyyyyYk",
            ".kYYYYk.",
            "..kkkk..");

    static final Sprite CLOCK = Sprite.of(
            "..kkkk..",
            ".kwwwwk.",
            "kwwkwwwk",
            "kwwkwwwk",
            "kwwkkkwk",
            "kwwwwwwk",
            ".kwwwwk.",
            "..kkkk..");

    static final Sprite HEART = Sprite.of(
            ".rr.rr.",
            "rprrrrr",
            "rrrrrrr",
            ".rrrrr.",
            "..rrr..",
            "...r...");

    static final Sprite STAR = Sprite.of(
            "......kk......",
            ".....kyyk.....",
            ".....kywk.....",
            "....kyywyk....",
            "kkkkkyyyyykkkk",
            "kyyyyyyyyyyyYk",
            ".kyywyyyyyyYk.",
            "..kyyyyyyyYk..",
            "...kyyyyyYk...",
            "..kyyyyyyYYk..",
            "..kyyYkkYYYk..",
            ".kyYk....kYYk.",
            ".kkk......kkk.");

    // ---------- Kitchen Decorations ----------

    static final Sprite BANANA_CHEF = Sprite.of(
            "......kkkkkk......",
            "....kkwwwwwwkk....",
            "...kwwwwwwwwwwk...",
            "...kgwwwwwwwwgk...",
            "....kggggggggk....",
            "....kyyyyyyyk.....",
            "...kyyyyyyyyYk....",
            "...kykyyyykyYk....",
            "...kyyyyyyyyYk....",
            "...kpyykkyypYk....",
            "...kyyyyyyyyYk....",
            "...kyyyyyyyYk.....",
            "....kyyyyyYYk.....",
            "....kyyyyyYk......",
            ".....kyyyYYk......",
            "......kYYYk.......",
            ".......kBk........");

    static final Sprite BANANA_BUNCH = Sprite.of(
            "......kBk.......",
            ".....kBBBk......",
            "....kykykyk.....",
            "...kyykyykyk....",
            "..kyyYkyyYkyk...",
            "..kyYk.kyYkyyk..",
            ".kyyk..kyykyyYk.",
            ".kBk...kBk.kYBk.",
            "..k.....k...kk..");

    static final Sprite CAT = Sprite.of(
            "..........k...k.",
            ".........kok.kok",
            "....kkkkkkoooook",
            "..kkoYoYokoooook",
            ".koooYoYokkokkok",
            "kookoooookoopook",
            "kokkkkooookooook",
            "koooooookkkkkkk.",
            ".kkkkkkkk.......");

    static final Sprite PLANT = Sprite.of(
            "......kk......",
            "..kk.kllk.kk..",
            ".kllkkeekkllk.",
            ".keeekeekeeek.",
            "..kEeekekeEk..",
            ".kkkkEeeEkkkk.",
            "klllekEEkellek",
            ".kEEEkEEkEEEk.",
            "..kkkkkkkkkk..",
            "..koooooooRk..",
            "...kooooooRk..",
            "...kooooooRk..",
            "....kkkkkkk...");

    static final Sprite VASE = Sprite.of(
            "..kk...kk...",
            ".kppk.kyyk..",
            ".kpyk.kyok..",
            "..kk.kkkk...",
            "..kEkkppk...",
            "...kEkpykk..",
            "...kEEkkEk..",
            "..kkkkkkkk..",
            "..kcccccuk..",
            "..kccccuuk..",
            "...kuuuuk...",
            "....kkkk....");

    static final Sprite CAKE = Sprite.of(
            "......kk......",
            ".....krrk.....",
            "......kk......",
            "..kkkkkkkkkk..",
            ".kwwwwwwwwwwk.",
            ".kwpwwpwwpwwk.",
            ".kppppppppppk.",
            ".kTTTTTTTTTTk.",
            ".kpppppppppwk.",
            "kggggggggggggk",
            ".kkkkkkkkkkkk.");

    static final Sprite JARS = Sprite.of(
            ".kkkk...kkkk..",
            ".kbbk...kbbk..",
            "kkkkkk.kkkkkk.",
            "kcrrrk.kceeek.",
            "krrrrk.keeeek.",
            "kwwwwk.kwwwwk.",
            "krrrrk.keeeek.",
            "krrrRk.keeeEk.",
            "kkkkkk.kkkkkk.");

    static final Sprite MOUSE = Sprite.of(
            "......kk....",
            ".....kpgk...",
            "...kkkggkk..",
            "..kgggggkgk.",
            ".kgggggggggk",
            "kkGggggggkk.",
            "p.kkpkkkpk..",
            ".pp.........");

    // ---------- Customers ----------

    static final Sprite[] CUSTOMERS = {
            Sprite.of(
                    ".kk......kk.",
                    "kbbk....kbbk",
                    "kbpbkkkkbpbk",
                    ".kbbbbbbbbk.",
                    "kbbbbbbbbbbk",
                    "kbbkbbbbkbbk",
                    "kbbbTkkTbbbk",
                    "kbbTTTTTTbbk",
                    "kbbTTTTTTbbk",
                    ".kbbTTTTbbk.",
                    "..kkkkkkkk.."),
            Sprite.of(
                    "..kk....kk..",
                    ".kwpk..kpwk.",
                    ".kwpk..kpwk.",
                    ".kwpkkkkpwk.",
                    "kwwwwwwwwwwk",
                    "kwwkwwwwkwwk",
                    "kpwwwppwwwpk",
                    "kwwwwwwwwwwk",
                    "kwwwwwwwwwwk",
                    ".kwwwwwwwwk.",
                    "..kkkkkkkk.."),
            Sprite.of(
                    "............",
                    ".kkk....kkk.",
                    "kwwwk..kwwwk",
                    "kwkwkkkkwkwk",
                    "kwwweeeewwwk",
                    "keeeeeeeeeek",
                    "kpeeeeeeeepk",
                    "keeeeeeeeeek",
                    "keeeeeeeeeek",
                    ".keeeeeeeek.",
                    "..kkkkkkkk.."),
            Sprite.of(
                    ".k........k.",
                    "kok......kok",
                    "kopk....kpok",
                    "koookkkkoook",
                    "kooYooooYook",
                    "kookooookook",
                    "kooooppooook",
                    "koowwwwwwook",
                    "koowwwwwwook",
                    ".kooooooook.",
                    "..kkkkkkkk..")
    };

    // ---------- Chef Animations ----------

    private static final String[] HAT = {
            ".....kkkkkk.....",
            "...kkwwwwwwkk...",
            "..kwwwwwwwwwwk..",
            "..kwwwwwwwwgwk..",
            "..kgwwwwwwwwgk..",
            "...kwwwwwwwwk...",
            "...kggggggggk..."
    };

    private static final String[] FRONT = {
            "..kBBssssssBBk..",
            "..kBssssssssBk..",
            "..ksskssssksSk..",
            "..kpsssssssspk..",
            "...kssskksssk...",
            "....kk2222kk....",
            "..kk11122111kk..",
            ".k111111111111k.",
            ".ks11wwwwww11sk.",
            ".kk1kwwwwwwk1kk.",
            "...kkwwwwwwkk..."
    };

    private static final String[] BACK = {
            "..kBBBBBBBBBBk..",
            "..kBBBBBBBBBBk..",
            "..ksBBBBBBBBsk..",
            "..kssBBBBBBssk..",
            "...kssssssssk...",
            "....kk2222kk....",
            "..kk11111111kk..",
            ".k111111111111k.",
            ".ks111w11w111sk.",
            ".kk1k11ww11k1kk.",
            "...kk111111kk..."
    };

    private static final String[] SIDE = {
            "...ksssssBBBk...",
            "..kssssssBBBk...",
            "..kskssssssBk...",
            "..kspssssssBk...",
            "...kkssssssk....",
            "....k2222kk.....",
            "....k211111k....",
            "...k11111111k...",
            "...kw11ss111k...",
            "...kww1kk111k...",
            "...kwwww1111k..."
    };

    private static final String[] LEGS_STAND = {
            "...kUUUkkUUUk...",
            "...kUUk..kUUk...",
            "..kXXXk..kXXXk..",
            "..kkkkk..kkkkk.."
    };

    private static final String[] LEGS_STEP = {
            "...kUUUkkUUUk...",
            "..kXXXk..kUUk...",
            "..kkkkk..kXXXk..",
            ".........kkkkk.."
    };

    private static final String[] LEGS_STEP_MIRRORED = {
            "...kUUUkkUUUk...",
            "...kUUk..kXXXk..",
            "..kXXXk..kkkkk..",
            "..kkkkk........."
    };

    private static final String[] SIDE_LEGS_STAND = {
            "....kUUUUUUk....",
            ".....kUUUUk.....",
            "....kXXXXXk.....",
            "....kkkkkkk....."
    };

    private static final String[] SIDE_LEGS_STEP = {
            "...kUUUkkUUUk...",
            "..kUUk....kUUk..",
            "..kXXk....kXXk..",
            "..kkkk....kkkk.."
    };

    static final class Chef {
        final Sprite[] down;
        final Sprite[] up;
        final Sprite[] left;
        final Sprite[] right;

        private Chef(Map<Character, Color> colors) {
            down = buildFrames(colors, FRONT, LEGS_STAND, LEGS_STEP, LEGS_STEP_MIRRORED);
            up = buildFrames(colors, BACK, LEGS_STAND, LEGS_STEP, LEGS_STEP_MIRRORED);
            left = buildFrames(colors, SIDE, SIDE_LEGS_STAND, SIDE_LEGS_STEP, SIDE_LEGS_STEP);
            right = new Sprite[left.length];
            for (int i = 0; i < left.length; i++) {
                right[i] = left[i].mirrored();
            }
        }

        private static Sprite[] buildFrames(
                Map<Character, Color> colors,
                String[] body,
                String[] standLegs,
                String[] stepLeft,
                String[] stepRight
        ) {
            return new Sprite[]{
                    combine(colors, body, standLegs),
                    combine(colors, body, stepLeft),
                    combine(colors, body, standLegs),
                    combine(colors, body, stepRight)
            };
        }

        private static Sprite combine(Map<Character, Color> colors, String[] body, String[] legs) {
            String[] rows = new String[HAT.length + body.length + legs.length];
            int index = 0;
            for (String line : HAT) {
                rows[index++] = line;
            }
            for (String line : body) {
                rows[index++] = line;
            }
            for (String line : legs) {
                rows[index++] = line;
            }
            return Sprite.recolored(colors, rows);
        }
    }

    static final Chef[] CHEFS = {
            createChefOne(),
            createChefTwo()
    };

    private static Chef createChefOne() {
        Map<Character, Color> colors = new HashMap<>();
        colors.put('1', new Color(0x3D7FD9));
        colors.put('2', new Color(0xFFD447));
        return new Chef(colors);
    }

    private static Chef createChefTwo() {
        Map<Character, Color> colors = new HashMap<>();
        colors.put('1', new Color(0xD9434E));
        colors.put('2', new Color(0xFFFAF0));
        colors.put('B', new Color(0xE07B2F));
        return new Chef(colors);
    }

    private Sprites() {
    }
}
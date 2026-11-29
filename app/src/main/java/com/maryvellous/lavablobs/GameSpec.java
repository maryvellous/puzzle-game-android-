package com.maryvellous.lavablobs;

/**
 * Playable, deliberately provisional content: scoring targets will be calibrated
 * with local game-session measurements. Both playable modes share the story unlock progression.
 */
final class GameSpec {
    final int id, shape, minScore, extraScore, goalTier, mergeGoal;
    final String name;
    final boolean endless;
    final boolean trial;

    private GameSpec(int id, String name, int shape, int minScore, int extraScore,
            int goalTier, int mergeGoal, boolean endless) {
        this.id=id; this.name=name; this.shape=shape;
        this.minScore=minScore; this.extraScore=extraScore;
        this.goalTier=goalTier; this.mergeGoal=mergeGoal;
        this.endless=endless; this.trial=!endless&&id<=-10;
    }

    static final GameSpec[] LEVELS = {
        new GameSpec(0,"Vaso",14,500,2200,5,0,false),
        new GameSpec(1,"Coppa",15,500,1450,6,0,false),
        new GameSpec(2,"Ampolla",16,500,2200,6,0,false),
        new GameSpec(3,"Caraffa",17,500,2500,7,0,false),
        new GameSpec(4,"Fiala",18,500,2700,7,0,false),
        new GameSpec(5,"Onde",19,500,2550,8,24,false),
        new GameSpec(6,"Bolla",20,500,2800,8,30,false),
        new GameSpec(7,"Clessidra",21,500,2550,8,36,false),
        new GameSpec(8,"Goccia",22,500,2450,9,40,false),
        new GameSpec(9,"Ovale",23,500,2850,9,44,false),
        new GameSpec(10,"Nodo",24,500,2750,9,48,false),
        new GameSpec(11,"Lobi",25,500,2900,10,52,false),
        new GameSpec(12,"Serpente",26,500,2500,8,40,false),
        new GameSpec(13,"Trifoglio",27,500,2600,8,42,false),
        new GameSpec(14,"Saetta",28,500,2500,8,42,false),
        new GameSpec(15,"Morsa",29,500,2700,9,46,false),
        new GameSpec(16,"Conchiglia",30,500,2700,9,46,false),
        new GameSpec(17,"Cactus",31,500,2800,9,48,false)
    };

    // Historical vessels retained for existing checkpoints and exact regression fixtures.
    // Never offered as a new game in the carousel.
    static final GameSpec[] ENDLESS = {
        new GameSpec(-1,"Vaso",0,0,0,0,0,true),
        new GameSpec(-2,"Anfora",1,0,0,0,0,true),
        new GameSpec(-3,"Onde",5,0,0,0,0,true)
    };

    // Separate stable IDs preserve independent records without colliding with
    // legacy endless (-1..-3), trials (-10..-12), or story (0..17).
    private static final int ENDLESS_ID_BASE=-100;
    static final GameSpec[] ENDLESS_LEVELS=buildEndlessLevels();
    private static GameSpec[] buildEndlessLevels(){
        GameSpec[] specs=new GameSpec[LEVELS.length];
        for(int i=0;i<specs.length;i++){
            GameSpec story=LEVELS[i];
            specs[i]=new GameSpec(ENDLESS_ID_BASE-i,story.name,story.shape,0,0,0,0,true);
        }
        return specs;
    }
    int storyIndex(){
        if(!endless&&!trial&&id>=0&&id<LEVELS.length)return id;
        int index=ENDLESS_ID_BASE-id;
        return endless&&index>=0&&index<LEVELS.length?index:-1;
    }
    boolean selectable(int highestUnlocked){
        int index=storyIndex();
        return index>=0&&index<=highestUnlocked;
    }

    // Side-by-side playtest: equal width and identical physics, different heights.
    // Neither trial scores nor completion can unlock story levels.
    static final GameSpec[] TRIALS = {
        new GameSpec(-10,"Prova A · 285",11,0,0,0,0,false),
        new GameSpec(-11,"Prova B · 340",12,0,0,0,0,false),
        new GameSpec(-12,"Prova C · 400",13,0,0,0,0,false)
    };

    int totalExtras() { return trial||endless?0:(mergeGoal>0?3:2); }
    boolean passed(long score) {return trial||endless||score>=minScore;}
    int extrasMask(long score,int maxTier,int merges) {
        if(endless||trial)return 0;
        int mask=0;
        if(score>=extraScore)mask|=1;
        if(maxTier+1>=goalTier)mask|=2;
        if(mergeGoal>0&&merges>=mergeGoal)mask|=4;
        return mask;
    }
    int extras(long score,int maxTier,int merges) {
        return Integer.bitCount(extrasMask(score,maxTier,merges));
    }
    static int pointsForMerge(int fromTier) {
        // New scoring scale: merge 1+1 => 2 is worth 10; each next
        // size is worth 1.6x, rounded to the nearest integer.
        double value=10.0*Math.pow(1.6,Math.max(0,fromTier));
        if(value>=2_000_000_000.0)return 2_000_000_000;
        return (int)Math.round(value);
    }
    static int rollDrop(java.util.Random random) {
        int roll=random.nextInt(100);
        if(roll<45)return 0;
        if(roll<73)return 1;
        if(roll<89)return 2;
        if(roll<97)return 3;
        return 4;
    }
}

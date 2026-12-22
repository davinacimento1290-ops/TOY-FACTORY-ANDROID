package com.toyfactory.android;

/**
 * Distinct architectural landmarks for the twelve connected factory sectors.
 * Geometry is intentionally lightweight and uses the existing GLES primitive
 * batcher; gameplay collision remains owned by FactoryWorld.
 */
final class FactorySectorSet {
    private FactorySectorSet() {}

    static final String[] NAMES = {
        "DEPÓSITO E OFICINA DO GRABPACK",
        "SUBESTAÇÃO DE ENERGIA",
        "FABRICAÇÃO E MONTAGEM",
        "LABORATÓRIO DE TESTES",
        "RECREAÇÃO E BRINQUEDOS",
        "COMPLEXO ESCOLAR",
        "COMPLEXO TÊXTIL",
        "LOGÍSTICA E TRANSPORTE",
        "PESQUISA SUBTERRÂNEA",
        "ARQUIVO MÉDICO",
        "NÚCLEO INDUSTRIAL",
        "INSTALAÇÃO DO PROTÓTIPO"
    };

    static void draw(GameRenderer g, int sector, float center, float t,
                     float spin, float pulse, int chaseSteps) {
        switch (sector) {
            case 0: depot(g, center, spin); break;
            case 1: power(g, center, t, pulse); break;
            case 2: assembly(g, center, spin, t); break;
            case 3: quality(g, center, pulse); break;
            case 4: recreation(g, center, t); break;
            case 5: school(g, center); break;
            case 6: textile(g, center, spin); break;
            case 7: logistics(g, center, spin, chaseSteps); break;
            case 8: research(g, center, t); break;
            case 9: medical(g, center); break;
            case 10: core(g, center, t); break;
            case 11: prototype(g, center, pulse); break;
            default: break;
        }
        if(g.isPurpleStarOn()) drawHiddenPassword(g,sector,center);
    }

    private static void drawHiddenPassword(GameRenderer g,int sector,float z) {
        int code=(sector*137+428)%1000;
        int a=code/100,b=(code/10)%10,c=code%10;
        drawDigit(g,a,-.72f,z);drawDigit(g,b,0f,z);drawDigit(g,c,.72f,z);
        g.cube(0f,2.05f,z-.10f,.18f,.18f,.06f,.68f,.24f,.96f,1);
    }

    private static void drawDigit(GameRenderer g,int value,float x,float z) {
        final int[][] segments={{0,1,2,3,4,5},{1,2},{0,1,6,4,3},{0,1,6,2,3},{5,6,1,2},{0,5,6,2,3},{0,5,6,4,3,2},{0,1,2},{0,1,2,3,4,5,6},{0,1,2,3,5,6}};
        boolean[] on=new boolean[7];for(int id:segments[value])on[id]=true;
        float[][] pos={{0f,2.62f},{.18f,2.44f},{.18f,2.20f},{0f,2.02f},{-.18f,2.20f},{-.18f,2.44f},{0f,2.32f}};
        for(int i=0;i<7;i++)if(on[i]){boolean horizontal=(i==0||i==3||i==6);g.cube(x+pos[i][0],pos[i][1],z-.12f,horizontal?.26f:.055f,horizontal?.055f:.22f,.07f,.72f,.24f,.98f,1);}
    }

    private static void depot(GameRenderer g,float z,float spin) {
        // Large parts racks, overhead hoist and a recognizable assembly island.
        for(int side=-1;side<=1;side+=2) for(int bay=0;bay<4;bay++) {
            float x=side* (23f+bay*3.1f), pz=z-24f+bay*15f;
            g.cube(x,2.6f,pz,1.0f,5.2f,1.0f,.35f,.42f,.44f,1);
            for(int shelf=0;shelf<3;shelf++)
                g.cube(x,1.0f+shelf*1.55f,pz,5.8f,.16f,2.4f,.48f,.52f,.50f,1);
            g.cube(x,3.8f,pz,1.5f,.9f,1.6f,.52f,.32f,.18f,1);
        }
        g.cube(0,1.0f,z-5f,12f,2f,8f,.16f,.21f,.23f,1);
        g.cube(0,2.2f,z-5f,9f,.22f,5f,.52f,.58f,.57f,1);
        g.cube(0,10.5f,z+18f,28f,.35f,.55f,.42f,.48f,.49f,1);
        g.cubeRotated(0,8.7f,z+18f,2.2f,3.6f,.8f,spin,.52f,.57f,.58f,1);
        g.cube(0,4.8f,z-5f,2.2f,1.2f,2.2f,.08f,.55f,.72f,1);
    }

    private static void power(GameRenderer g,float z,float t,float pulse) {
        for(int i=0;i<5;i++) {
            float x=-28f+i*14f;
            g.cube(x,2.6f,z-20f,7f,5.2f,8f,.20f,.27f,.29f,1);
            for(int coil=0;coil<3;coil++)
                g.cubeRotated(x-2.0f+coil*2f,5.5f,z-20f,1.1f,1.1f,6.8f,
                    (float)Math.sin(t*1.3f+coil)*3f,.72f,.48f,.16f,1);
            g.cube(x,5.5f,z-15.5f,6.4f,.18f,.22f,.08f,.62f,.46f,1);
        }
        g.cube(0,7.5f,z+16f,34f,.5f,.8f,.28f,.34f,.36f,1);
        for(int i=0;i<7;i++) g.cube(-30f+i*10f,7.5f,z+16f,.35f,.75f,.95f,
            .10f,.55f+.25f*pulse,.35f,1);
    }

    private static void assembly(GameRenderer g,float z,float spin,float t) {
        for(int lane=-1;lane<=1;lane++) {
            float x=lane*12f;
            g.cube(x,.9f,z,5.5f,.5f,66f,.20f,.25f,.27f,1);
            for(int roller=0;roller<13;roller++)
                g.cubeRotated(x,.58f,z-29f+roller*4.8f,5.2f,.16f,.16f,
                    spin,.42f,.48f,.49f,1);
            for(int press=0;press<2;press++) {
                float pz=z-18f+press*36f;
                float y=4.0f+.28f*(float)Math.sin(t*1.6f+lane+press);
                g.cube(x,y,pz,4.2f,7f,4.8f,.30f,.37f,.39f,1);
                g.cube(x,y-2.2f,pz,3.2f,.35f,3.6f,.76f,.43f,.12f,1);
            }
        }
    }

    private static void quality(GameRenderer g,float z,float pulse) {
        for(int i=0;i<4;i++) {
            float x=-27f+i*18f;
            g.cube(x,4.4f,z-18f,1.0f,8.8f,1.0f,.40f,.47f,.48f,1);
            g.cube(x,8.7f,z-18f,12f,.55f,1.0f,.36f,.43f,.44f,1);
            g.cube(x,2.0f,z-18f,8f,.18f,12f,.14f,.19f,.21f,1);
            g.cube(x,6.4f,z-18f,3.0f,.12f,.18f,.12f,.60f+.2f*pulse,.68f,1);
        }
        g.cube(0,1.2f,z+22f,18f,2.4f,8f,.22f,.29f,.31f,1);
        g.cube(0,3.0f,z+22f,12f,.16f,6f,.13f,.46f,.52f,1);
    }

    private static void research(GameRenderer g,float z,float t) {
        for(int pod=0;pod<6;pod++) {
            float x=(pod%2==0?-23f:23f), pz=z-25f+(pod/2)*22f;
            g.cube(x,3.4f,pz,7.0f,6.8f,7.0f,.10f,.25f,.30f,1);
            g.cube(x,3.4f,pz-3.65f,5.5f,5.4f,.16f,.12f,.52f,.60f,1);
            g.cube(x,6.9f,pz,7.5f,.28f,7.5f,.34f,.42f,.44f,1);
        }
        g.cube(0,8.8f,z+20f,36f,.3f,1.0f,.25f,.32f,.34f,1);
        g.cubeRotated(0,7.8f,z+20f,1.0f,2.2f,.6f,(float)Math.sin(t)*5f,.65f,.72f,.73f,1);
    }

    private static void recreation(GameRenderer g,float z,float t) {
        // Abandoned staff recreation hall: collapsed seating and inactive play rigs.
        g.cube(-20f,1.3f,z-18f,12f,2.6f,18f,.25f,.20f,.16f,1);
        g.cube(20f,1.3f,z-18f,12f,2.6f,18f,.19f,.25f,.26f,1);
        for(int row=0;row<4;row++) for(int seat=0;seat<5;seat++) {
            float x=-27f+seat*3.5f;
            g.cube(x,.65f+row*.08f,z-28f+row*4f,2.8f,1.0f,2.0f,
                .34f,.24f,.18f,1);
        }
        for(int i=0;i<3;i++) {
            float x=-18f+i*18f;
            g.cube(x,5.8f,z+16f,1.2f,11.6f,1.2f,.36f,.42f,.43f,1);
            g.cubeRotated(x,11.2f,z+16f,8f,.45f,.6f,
                (float)Math.sin(t*.35f+i)*8f,.58f,.46f,.28f,1);
        }
    }

    private static void school(GameRenderer g,float z) {
        // Aged classrooms, teacher boards and locker banks; the main aisle stays open.
        for(int room=0;room<3;room++) {
            float rz=z-22f+room*20f;
            g.cube(-24f,3.2f,rz,10f,6.4f,.20f,.30f,.36f,.35f,1);
            g.cube(24f,3.2f,rz,10f,6.4f,.20f,.30f,.36f,.35f,1);
            g.cube(-24f,2.0f,rz-5.8f,6.2f,2.2f,.16f,.08f,.24f,.28f,1);
            g.cube(24f,2.0f,rz-5.8f,6.2f,2.2f,.16f,.08f,.24f,.28f,1);
        }
        for(int locker=0;locker<10;locker++) {
            float x=-25f+locker*5.5f;
            g.cube(x,1.45f,z+29f,1.25f,2.9f,.72f,.25f,.32f,.34f,1);
            g.cube(x,1.45f,z+28.60f,.06f,2.45f,.04f,.58f,.62f,.60f,1);
        }
        for(int row=0;row<2;row++)for(int desk=0;desk<4;desk++) {
            float x=-12f+desk*8f,zz=z-5f+row*5f;
            g.cube(x,.88f,zz,2.5f,.18f,1.5f,.42f,.34f,.23f,1);
            g.cube(x,.43f,zz,.12f,.72f,.12f,.27f,.30f,.31f,1);
            g.cube(x+.95f,.43f,zz,.12f,.72f,.12f,.27f,.30f,.31f,1);
        }
    }

    private static void medical(GameRenderer g,float z) {
        for(int cabinet=0;cabinet<6;cabinet++) {
            float x=-30f+cabinet*12f;
            g.cube(x,2.2f,z-18f,5f,4.4f,2f,.32f,.39f,.40f,1);
            g.cube(x,4.45f,z-18f,4.6f,.12f,1.8f,.55f,.40f,.22f,1);
        }
        for(int bed=0;bed<3;bed++) {
            float x=-18f+bed*18f;
            g.cube(x,.72f,z+12f,3.4f,.28f,7f,.72f,.75f,.72f,1);
            g.cube(x,1.35f,z+9f,3.4f,1.0f,.25f,.38f,.43f,.45f,1);
            g.cube(x,1.18f,z+12f,2.8f,.12f,5.8f,.82f,.84f,.78f,1);
        }
    }

    private static void textile(GameRenderer g,float z,float spin) {
        for(int row=0;row<3;row++) {
            float x=-22f+row*22f;
            g.cube(x,2.0f,z-18f,5.5f,4f,44f,.18f,.24f,.26f,1);
            for(int spool=0;spool<6;spool++) {
                float pz=z-36f+spool*13f;
                g.cubeRotated(x,3.4f,pz,3.6f,.45f,1.2f,spin,
                    .55f,.32f,.18f,1);
                g.cube(x,4.4f,pz,3.8f,.18f,.22f,.70f,.55f,.30f,1);
            }
        }
        for(int i=0;i<5;i++) g.cube(-30f+i*15f,7.2f,z+20f,.24f,.24f,45f,
            .65f,.42f,.18f,1);
    }

    private static void logistics(GameRenderer g,float z,float spin,int chaseSteps) {
        for(int side=-1;side<=1;side+=2) {
            float x=side*5.5f;
            g.cube(x,.22f,z-4f,.35f,.3f,68f,.50f,.54f,.55f,1);
            g.cube(x+side*2.4f,.22f,z-4f,.35f,.3f,68f,.50f,.54f,.55f,1);
        }
        for(int sleeper=0;sleeper<12;sleeper++)
            g.cube(0,.08f,z-34f+sleeper*5.8f,16f,.2f,.65f,.31f,.26f,.19f,1);
        float trainZ=z+(chaseSteps>0?10f:-10f);
        g.cube(0,2.7f,trainZ,20f,5.0f,10f,.14f,.22f,.26f,1);
        for(int window=0;window<6;window++)
            g.cube(-8f+window*3.2f,3.3f,trainZ-5.08f,2.0f,1.3f,.12f,
                .10f,.48f,.56f,1);
        g.cube(0,5.4f,z+28f,28f,.25f,1.2f,.33f,.40f,.42f,1);
    }

    private static void archives(GameRenderer g,float z) {
        for(int side=-1;side<=1;side+=2) for(int row=0;row<4;row++) {
            float x=side*(22f+row*2.2f), pz=z-25f+row*16f;
            g.cube(x,3.6f,pz,1.2f,7.2f,12f,.32f,.39f,.40f,1);
            for(int shelf=0;shelf<5;shelf++)
                g.cube(x-side*.9f,.8f+shelf*1.3f,pz,2.2f,.12f,11f,
                    .55f,.40f,.22f,1);
        }
        g.cube(0,1.0f,z+20f,16f,2f,8f,.17f,.22f,.24f,1);
    }

    private static void robotics(GameRenderer g,float z,float t,float spin) {
        for(int arm=0;arm<5;arm++) {
            float x=-28f+arm*14f, pz=z-18f+(arm%2)*34f;
            g.cube(x,4.5f,pz,1.0f,9f,1.0f,.38f,.44f,.45f,1);
            g.cubeRotated(x+2.4f,8.6f,pz,5.2f,.6f,.7f,
                (float)Math.sin(t*1.1f+arm)*24f,.50f,.56f,.57f,1);
            g.cubeRotated(x+4.6f,6.4f,pz,1.0f,4.5f,.8f,
                spin,.64f,.69f,.68f,1);
        }
    }

    private static void core(GameRenderer g,float z,float t) {
        for(int furnace=0;furnace<4;furnace++) {
            float x=-24f+furnace*16f;
            g.cube(x,4.5f,z-20f,8f,9f,10f,.07f,.10f,.12f,1);
            g.cube(x,4.5f,z-14.8f,4f,4.5f,.18f,
                .72f,.20f,.08f,1);
            g.cube(x,10.0f,z-20f,2.4f,2f,2.4f,.34f,.40f,.42f,1);
        }
        for(int pipe=0;pipe<6;pipe++)
            g.cube(-30f+pipe*12f,11.5f,z+18f,.42f,.42f,48f,.35f,.42f,.44f,1);
        g.cube(0,1.2f,z+20f,24f,2.4f,10f,.17f,.22f,.24f,1);
    }

    private static void prototype(GameRenderer g,float z,float pulse) {
        // Restricted containment spine: narrow central silhouette with isolated cells.
        for(int cell=0;cell<5;cell++) {
            float x=-30f+cell*15f;
            g.cube(x,4.0f,z-20f,10f,8f,18f,.09f,.14f,.17f,1);
            g.cube(x,4.0f,z-10.6f,7.5f,5.6f,.16f,.12f,.38f,.44f,1);
            g.cube(x,8.3f,z-20f,10.4f,.22f,18.4f,.31f,.38f,.40f,1);
        }
        g.cube(0,6.0f,z+20f,34f,12f,1.0f,.11f,.16f,.18f,1);
        g.cube(0,1.0f,z+20f,20f,2f,12f,.19f,.23f,.24f,1);
        g.cube(0,9.0f,z+20f,8f,.25f,.35f,.65f,.12f,.10f,1);
        g.cube(-17f,5.0f,z+20f,.25f,10f,.25f,.65f,.12f,.10f,1);
        g.cube(17f,5.0f,z+20f,.25f,10f,.25f,.65f,.12f,.10f,1);
    }
}

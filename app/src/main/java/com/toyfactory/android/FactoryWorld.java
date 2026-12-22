package com.toyfactory.android;

/**
 * First explorable factory block. Geometry is deliberately assembled from
 * reusable primitives so it stays lightweight on Android GLES 3.0.
 * Animated machinery is driven by elapsed realtime (never frame-count based).
 */
final class FactoryWorld {
    private FactoryWorld() {}

    static void draw(GameRenderer g, long now,float playerZ) {
        float t = now * 0.001f;
        float spin = (t * 72f) % 360f;
        float pulse = .5f + .5f * (float)Math.sin(t * 3.4f);

        // Main service corridor connecting the medical wing to production.
        g.cube(0,-.18f,-22f,6.8f,.30f,17.5f,.16f,.19f,.20f,1);
        g.cube(0,4.25f,-22f,6.8f,.22f,17.5f,.09f,.12f,.14f,1);
        g.cube(-3.35f,2f,-22f,.18f,4.2f,17.5f,.20f,.25f,.27f,1);
        g.cube(3.35f,2f,-22f,.18f,4.2f,17.5f,.20f,.25f,.27f,1);
        for(int i=0;i<6;i++){
            float z=-15.5f-i*2.65f;
            g.cube(0,4.05f,z,1.05f,.08f,.42f,.24f,.32f,.34f,1);
            g.cube(0,3.98f,z,.72f,.035f,.22f,.18f,.68f,.72f,1);
            g.cube(-2.98f,3.55f,z,.22f,.18f,.22f,.72f,.24f,.12f,1);
            g.cube(2.98f,3.55f,z,.22f,.18f,.22f,.72f,.24f,.12f,1);
        }
        // Exposed pipe runs and structural ribs.
        for(int i=0;i<7;i++){
            float z=-16f-i*2.2f;
            g.cube(-2.45f,3.72f,z,.13f,.13f,2.2f,.38f,.48f,.49f,1);
            g.cube(2.45f,3.72f,z,.13f,.13f,2.2f,.38f,.48f,.49f,1);
        }

        // Production hall: broad floor, high ceiling and steel frame.
        g.cube(0,-.22f,-43.5f,21f,.34f,28f,.19f,.22f,.22f,1);
        g.cube(0,7.2f,-43.5f,21f,.30f,28f,.10f,.13f,.15f,1);
        g.cube(-10.45f,3.5f,-43.5f,.30f,7.2f,28f,.19f,.24f,.25f,1);
        g.cube(10.45f,3.5f,-43.5f,.30f,7.2f,28f,.19f,.24f,.25f,1);
        // Wide doorway connects production to the storage wing.
        g.cube(-6.7f,3.5f,-57.35f,7.6f,7.2f,.30f,.17f,.22f,.24f,1);
        g.cube(6.7f,3.5f,-57.35f,7.6f,7.2f,.30f,.17f,.22f,.24f,1);
        for(int i=0;i<8;i++){
            float z=-31f-i*3.35f;
            g.cube(-9.7f,3.5f,z,.42f,7f,.42f,.30f,.36f,.37f,1);
            g.cube(9.7f,3.5f,z,.42f,7f,.42f,.30f,.36f,.37f,1);
            g.cube(0,6.9f,z,19.5f,.25f,.28f,.33f,.39f,.40f,1);
        }

        // Twin conveyors with rollers and animated drive drums.
        for(int lane=0;lane<2;lane++){
            float x=lane==0?-4.4f:4.4f;
            g.cube(x,.88f,-43.5f,2.0f,.40f,17f,.25f,.30f,.31f,1);
            g.cube(x,1.12f,-43.5f,1.72f,.10f,16.6f,.12f,.16f,.17f,1);
            for(int r=0;r<13;r++){
                float z=-35.8f-r*1.28f;
                g.cubeRotated(x,.68f,z,1.82f,.12f,.12f,spin,.43f,.49f,.50f,1);
            }
            g.cubeRotated(x,1.03f,-35.0f,.52f,.52f,.52f,spin,.54f,.59f,.58f,1);
            g.cubeRotated(x,1.03f,-52.0f,.52f,.52f,.52f,-spin,.54f,.59f,.58f,1);
        }

        // Large assembly stations, control consoles and moving gear assemblies.
        for(int station=0;station<4;station++){
            float x=-7.0f+station*4.65f;
            float z=-39.0f-(station%2)*7.0f;
            g.cube(x,1.15f,z,2.15f,2.25f,2.0f,.25f,.30f,.32f,1);
            g.cube(x,2.35f,z,1.78f,.16f,1.65f,.36f,.44f,.45f,1);
            g.cube(x,2.65f,z,1.45f,.38f,.12f,.08f,.13f,.15f,1);
            g.cube(x-.42f,2.67f,z-.08f,.20f,.12f,.06f,.12f,.78f,.72f,1);
            g.cube(x,2.67f,z-.08f,.20f,.12f,.06f,.82f,.56f,.14f,1);
            g.cube(x+.42f,2.67f,z-.08f,.20f,.12f,.06f,.72f,.16f,.12f,1);
            g.cubeRotated(x,3.35f,z,1.05f,.14f,.14f,spin*(station%2==0?1:-1),.68f,.73f,.72f,1);
            g.cubeRotated(x,3.35f,z,.14f,1.05f,.14f,spin*(station%2==0?1:-1),.68f,.73f,.72f,1);
            float pressY=2.92f+.28f*(float)Math.sin(t*1.65f+station*1.2f);
            g.cube(x,pressY,z,.62f,.48f,.72f,.52f,.58f,.58f,1);
            g.cube(x,pressY-.31f,z,.38f,.18f,.48f,.72f,.62f,.20f,1);
        }

        g.drawBlenderMachine(-7.0f,.18f,-39.0f,.66f,0f);

        // Overhead pipe manifold and suspended cable trays.
        for(int p=0;p<5;p++){
            float x=-7.5f+p*3.75f;
            g.cube(x,6.15f,-43.5f,.20f,.20f,25f,.35f,.43f,.45f,1);
            g.cube(x,5.78f,-43.5f,.10f,.10f,25f,.68f,.43f,.18f,1);
        }
        g.cube(0,5.5f,-43.5f,18f,.12f,.22f,.20f,.29f,.32f,1);
        for(int c=0;c<5;c++){
            float z=-34f-c*4.5f;
            g.cube(-8.5f,5.1f,z,.12f,1.1f,.12f,.35f,.40f,.42f,1);
            g.cube(8.5f,5.1f,z,.12f,1.1f,.12f,.35f,.40f,.42f,1);
        }

        // Cargo pallets and storage racks placed along the hall edges.
        for(int row=0;row<3;row++){
            for(int n=0;n<3;n++){
                float x=(row%2==0?-8.2f:8.2f)+(n-1)*.72f;
                float z=-34f-row*7.0f-n*.45f;
                g.cube(x,.30f,z,.82f,.30f,.82f,.36f,.25f,.16f,1);
                g.cube(x,.95f,z,.70f,1.05f,.70f,.42f,.34f,.22f,1);
                g.cube(x,1.50f,z,.72f,.08f,.72f,.55f,.43f,.26f,1);
            }
        }
        // Warning beacons pulse softly; no flashing strobe.
        g.cube(-9.65f,5.9f,-34f,.34f,.34f,.34f,.55f+.35f*pulse,.12f,.06f,1);
        g.cube(9.65f,5.9f,-50f,.34f,.34f,.34f,.08f,.42f+.30f*pulse,.72f,1);

        // Side maintenance rooms, open to the main production floor.
        room(g,-7.0f,-44.0f,6.0f,8.0f,.20f,.25f,.27f,true);
        room(g,7.0f,-44.0f,6.0f,8.0f,.22f,.25f,.27f,false);
        // Left: chilled storage racks and insulated tanks.
        for(int i=0;i<3;i++){
            float z=-41f-i*2.0f;
            g.cube(-7.2f,1.35f,z,3.8f,.18f,.18f,.42f,.55f,.58f,1);
            g.cube(-8.8f,2.05f,z, .22f,1.25f,.22f,.38f,.48f,.52f,1);
            g.cube(-7.2f,2.05f,z, .22f,1.25f,.22f,.38f,.48f,.52f,1);
            g.cube(-5.6f,2.05f,z, .22f,1.25f,.22f,.38f,.48f,.52f,1);
        }
        g.cube(-8.3f,.95f,-47f,1.0f,1.8f,1.0f,.24f,.37f,.43f,1);
        g.cube(-8.3f,1.95f,-47f,.72f,.16f,.72f,.55f,.72f,.78f,1);
        // Right: inspection lab with illuminated benches.
        for(int i=0;i<3;i++){
            float z=-41f-i*2.0f;
            g.cube(7.2f,1.1f,z,3.8f,.16f,.75f,.28f,.34f,.36f,1);
            g.cube(7.2f,1.25f,z-.12f,3.4f,.08f,.50f,.12f,.38f,.42f,1);
            g.cube(5.6f,1.8f,z,.12f,1.2f,.12f,.45f,.52f,.53f,1);
            g.cube(8.8f,1.8f,z,.12f,1.2f,.12f,.45f,.52f,.53f,1);
        }
        g.cube(7.2f,2.55f,-47f,3.2f,.10f,.45f,.14f,.52f,.58f,1);

        // Final storage wing: a second connected space beyond the assembly hall.
        g.cube(0,-.20f,-68f,16f,.32f,22f,.16f,.19f,.20f,1);
        g.cube(0,6.0f,-68f,16f,.22f,22f,.09f,.12f,.14f,1);
        g.cube(-8f,3f,-68f,.22f,6f,22f,.18f,.23f,.25f,1);
        g.cube(8f,3f,-68f,.22f,6f,22f,.18f,.23f,.25f,1);
        g.cube(-5.2f,3f,-79f,5.6f,6f,.22f,.18f,.23f,.25f,1);
        g.cube(5.2f,3f,-79f,5.6f,6f,.22f,.18f,.23f,.25f,1);
        for(int rack=0;rack<5;rack++){
            float x=-6.0f+rack*3f;
            g.cube(x,2.1f,-67f,.18f,4.0f,5.5f,.36f,.43f,.44f,1);
            for(int shelf=0;shelf<3;shelf++){
                float y=.9f+shelf*1.25f;
                g.cube(x,y,-67f,2.6f,.12f,5.5f,.48f,.55f,.54f,1);
                g.cube(x-.7f,y+.40f,-67f,1.0f,.72f,1.0f,.42f,.30f,.22f,1);
                g.cube(x+.65f,y+.40f,-67f,1.0f,.72f,1.0f,.32f,.38f,.42f,1);
            }
        }
        // Blender-made fan housing; Java animates the rotor blades independently.
        g.drawBlenderFan(0,4.2f,-78.7f,.82f,0f);
        g.cube(0,4.2f,-78.7f,2.1f,2.1f,.16f,.12f,.17f,.19f,1);
        for(int blade=0;blade<4;blade++){
            g.cubeRotated(0,4.2f,-78.55f,1.65f,.12f,.08f,spin+blade*90f,.55f,.63f,.64f,1);
        }
        g.cube(0,4.2f,-78.42f,.30f,.30f,.18f,.72f,.75f,.72f,1);
        drawExpandedFactory(g,t,spin,pulse,playerZ);
    }

    /** Twelve additional 80m districts extend the playable route to thirteen times its original length. */
    private static void drawExpandedFactory(GameRenderer g,float t,float spin,float pulse,float playerZ){
        int chaseSteps=g.getStoryDelayCount();
        float mechanismSpin=chaseSteps>=2?spin*.08f:spin;
        float[] colorsR={.13f,.10f,.16f,.12f,.18f,.12f,.16f,.11f,.16f,.12f,.17f,.10f};
        float[] colorsG={.18f,.15f,.20f,.17f,.20f,.18f,.17f,.19f,.16f,.18f,.15f,.19f};
        float[] colorsB={.20f,.22f,.23f,.20f,.21f,.20f,.19f,.22f,.20f,.24f,.22f,.23f};
        for(int sector=0;sector<12;sector++){
            float center=-120f-sector*80f;
            if(Math.abs(center-playerZ)>112f)continue;
            g.cube(0,-.28f,center,80f,.55f,80f,colorsR[sector],colorsG[sector],colorsB[sector],1);
            g.cube(0,14.1f,center,80f,.45f,80f,.055f,.075f,.085f,1);
            g.cube(-39.7f,7f,center,.60f,14f,80f,.15f,.20f,.22f,1);
            g.cube(39.7f,7f,center,.60f,14f,80f,.15f,.20f,.22f,1);
            // Broad, aligned openings keep all twelve districts physically connected.
            for(float edge:new float[]{center-40f,center+40f}){
                g.cube(-24f,7f,edge,32f,14f,.45f,.12f,.17f,.19f,1);
                g.cube(24f,7f,edge,32f,14f,.45f,.12f,.17f,.19f,1);
            }
            for(int bay=0;bay<5;bay++){
                float z=center-32f+bay*16f;
                g.cube(-35f,7f,z,.8f,14f,.8f,.30f,.36f,.38f,1);
                g.cube(35f,7f,z,.8f,14f,.8f,.30f,.36f,.38f,1);
                g.cube(0,13.1f,z,70f,.28f,.35f,.30f,.37f,.39f,1);
                g.cube(-29f,11.7f,z,.22f,.22f,15f,.38f,.45f,.46f,1);
                g.cube(29f,11.7f,z,.22f,.22f,15f,.38f,.45f,.46f,1);
                g.cube(-29f,11.3f,z,.10f,.10f,15f,.75f,.40f,.14f,1);
                g.cube(29f,11.3f,z,.10f,.10f,15f,.75f,.40f,.14f,1);
            }
            // Two functional side rooms per district, with real door openings into the main spine.
            float roomR=.16f+.015f*(sector%3),roomG=.22f+.012f*(sector%4),roomB=.25f+.01f*(sector%5);
            roomModule(g,-28f,center+8f,18f,22f,roomR,roomG,roomB);
            roomModule(g,28f,center+8f,18f,22f,roomR,roomG,roomB);
            // Distinct sector machinery and animation, with a wide central traversal lane.
            for(int side=-1;side<=1;side+=2){
                for(int machine=0;machine<3;machine++){
                    float x=side*(18f+machine*8f);
                    float z=center-17f+machine*17f;
                    g.cube(x,1.55f,z,5.4f,3.1f,6.2f,.19f,.25f,.27f,1);
                    g.cube(x,3.25f,z,4.5f,.24f,4.8f,.34f,.42f,.44f,1);
                    g.cube(x,4.2f,z,2.8f,.18f,.22f,.12f,.62f,.68f,1);
                    g.cubeRotated(x,4.8f,z,1.25f,.12f,.12f,mechanismSpin*(sector%2==0?1:-1),.64f,.70f,.68f,1);
                    float pistonY=3.65f+.34f*(float)Math.sin(t*1.4f+sector+machine);
                    g.cube(x,pistonY,z,.52f,.75f,.52f,.70f,.48f,.16f,1);
                }
            }
            // Conveyor lane with moving rollers.
            g.cube(0,.72f,center,7.2f,.38f,62f,.22f,.27f,.29f,1);
            for(int roller=0;roller<18;roller++){
                float z=center-29f+roller*3.4f;
                g.cubeRotated(0,.50f,z,6.8f,.13f,.13f,spin,.42f,.48f,.49f,1);
            }
            g.cube(-5f,2.2f,center-35f,.16f,3.2f,.16f,.70f,.44f,.12f,1);
            g.cube(5f,2.2f,center-35f,.16f,3.2f,.16f,.70f,.44f,.12f,1);
            g.cube(0,5.7f,center+34f,5.8f,.22f,.30f,.10f,.16f,.18f,1);
            g.cube(0,5.7f,center+33.8f,3.6f,.10f,.08f,.10f,.72f,.76f,1);
            g.cube(-36f,10.8f,center+20f,.5f,.5f,.5f,.70f,.16f,.08f,1);
            g.cube(36f,10.8f,center-20f,.5f,.5f,.5f,.08f,.58f,.70f,1);
            if(sector==1){
                for(int pod=0;pod<4;pod++){float x=(pod%2==0?-22f:22f),z=center-22f+(pod/2)*42f;g.cube(x,1.5f,z,3.2f,3.0f,3.2f,.10f,.25f,.31f,1);g.cube(x,3.15f,z,2.6f,.22f,2.6f,.30f,.68f,.76f,1);g.cube(x,1.7f,z-1.7f,1.5f,1.8f,.12f,.12f,.62f,.70f,1);}
            }else if(sector==2){
                for(int rail=-1;rail<=1;rail+=2){g.cube(rail*4f,.18f,center,.24f,.30f,72f,.48f,.53f,.54f,1);}
                for(int sleeper=0;sleeper<12;sleeper++)g.cube(0,.05f,center-34f+sleeper*6.1f,9.5f,.18f,.55f,.31f,.27f,.20f,1);
                float trainZ=chaseSteps>0?center+12f:center-12f;
                g.cube(0,2.35f,trainZ,22f,4.2f,9f,.16f,.23f,.27f,1);
                g.cube(0,4.55f,center-12f,20f,.18f,8f,.25f,.32f,.35f,1);
                for(int win=0;win<6;win++)g.cube(-8.5f+win*3.4f,3.0f,center-7.35f,2.1f,1.25f,.08f,.10f,.48f,.56f,1);
                g.cube(13f,1.1f,center,2.2f,2.2f,1.2f,.22f,.30f,.32f,1);
                g.cubeRotated(13f,2.35f,center,.18f,.65f,.18f,chaseSteps>0?72f:0f,.78f,.53f,.15f,1);
                g.cube(13f,2.72f,center,.42f,.18f,.42f,.85f,.68f,.22f,1);
                g.cube(13f,2.95f,center-.42f,1.2f,.12f,.08f,.12f,.72f,.75f,1);
            }else if(sector==3){
                for(int unit=0;unit<4;unit++){float x=(unit%2==0?-22f:22f),z=center-20f+(unit/2)*40f;g.cube(x,2.3f,z,8f,4.5f,8f,.20f,.27f,.29f,1);for(int coil=0;coil<3;coil++)g.cube(x-2.4f+coil*2.4f,4.8f,z,1.2f,.35f,5.8f,.65f,.43f,.16f,1);g.cube(x,5.25f,z,7f,.18f,6f,.12f,.58f,.48f,1);}
                g.cube(0,2.0f,center,12f,3.8f,12f,.13f,.20f,.22f,1);
                g.cube(-13f,1.1f,center-12f,2.5f,2.2f,1.4f,.24f,.31f,.33f,1);
                g.cubeRotated(-13f,2.35f,center-12f,.16f,.7f,.16f,chaseSteps>1?72f:0f,.82f,.54f,.14f,1);
                g.cube(-13f,2.75f,center-12f,.42f,.18f,.42f,.86f,.68f,.22f,1);
            }else if(sector==4){
                for(int pallet=0;pallet<10;pallet++){float x=-30f+(pallet%5)*15f,z=center-25f+(pallet/5)*45f;g.cube(x,.45f,z,4.5f,.65f,4.5f,.42f,.27f,.15f,1);g.cube(x,1.65f,z,3.8f,1.8f,3.8f,.54f,.40f,.22f,1);g.cube(x,2.65f,z,4.0f,.12f,4.0f,.68f,.54f,.31f,1);}
                g.cube(13f,1.1f,center-28f,2.6f,2.4f,1.4f,.22f,.29f,.31f,1);
                g.cubeRotated(13f,2.5f,center-28f,.18f,.72f,.18f,chaseSteps>2?72f:0f,.82f,.55f,.14f,1);
                g.cube(13f,2.9f,center-28f,.44f,.18f,.44f,.86f,.69f,.22f,1);
                if(chaseSteps>=3)g.cube(0,6.2f,center-16f,70f,12f,.55f,.23f,.31f,.34f,1);
            }else if(sector==5){
                // School/recreation annex: classrooms, lockers, activity hall and staff office.
                g.cube(0,.12f,center,62f,.24f,66f,.24f,.25f,.23f,1);
                g.cube(0,11.6f,center,62f,.24f,66f,.13f,.16f,.17f,1);
                for(int room=0;room<3;room++){
                    float z=center-23f+room*22f;
                    g.cube(-21f,3.1f,z,18f,6.2f,.18f,.31f,.36f,.35f,1);
                    g.cube(21f,3.1f,z,18f,6.2f,.18f,.31f,.36f,.35f,1);
                    g.cube(-29.5f,3.1f,z,.18f,6.2f,20f,.31f,.36f,.35f,1);
                    g.cube(29.5f,3.1f,z,.18f,6.2f,20f,.31f,.36f,.35f,1);
                    g.cube(-21f,2.3f,z-9.7f,5.2f,2.2f,.18f,.07f,.28f,.32f,1);
                    g.cube(21f,2.3f,z-9.7f,5.2f,2.2f,.18f,.07f,.28f,.32f,1);
                    for(int desk=0;desk<4;desk++){
                        float dx=-26f+(desk%2)*9f,dz=z-3f+(desk/2)*5.5f;
                        g.cube(dx,.85f,dz,2.3f,.18f,1.3f,.42f,.34f,.23f,1);
                        g.cube(dx,.42f,dz, .12f,.72f,.12f,.27f,.30f,.31f,1);
                        g.cube(dx+.9f,.42f,dz,.12f,.72f,.12f,.27f,.30f,.31f,1);
                    }
                }
                for(int locker=0;locker<12;locker++){
                    float x=-25f+locker*4.5f;
                    g.cube(x,1.45f,center+31f,1.2f,2.9f,.75f,.27f,.34f,.36f,1);
                    g.cube(x,1.45f,center+30.58f,.06f,2.5f,.04f,.62f,.68f,.67f,1);
                }
                g.drawProductionAsset(36,-17f,.02f,center+5f,.92f,0f);
                g.drawProductionAsset(37,-13f,.02f,center+5f,.92f,0f);
                g.drawProductionAsset(38,17f,.02f,center+5f,.92f,0f);
                g.drawProductionAsset(39,21f,.02f,center+5f,.92f,0f);
            }else if(sector==6){
                // Textile complex: loom frames, fabric rolls, suspended cloth and winding stations.
                for(int loom=0;loom<6;loom++){
                    float x=-30f+loom*12f,z=center-20f+(loom%2)*38f;
                    g.cube(x,3.1f,z,4.8f,6.2f,2.2f,.24f,.31f,.33f,1);
                    g.cube(x,6.15f,z,5.4f,.22f,2.8f,.46f,.52f,.53f,1);
                    g.cube(x,1.05f,z,4.2f,.22f,2.0f,.34f,.39f,.40f,1);
                    for(int beam=0;beam<5;beam++)g.cube(x-1.5f+beam*.75f,3.2f,z-.95f,.10f,4.2f,.10f,.68f,.55f,.24f,1);
                    g.cube(x,3.0f,z+1.25f,3.8f,3.8f,.12f,.36f,.45f,.47f,1);
                    g.cubeRotated(x,1.8f,z-1.35f,3.5f,.24f,.24f,spin,.46f,.51f,.52f,1);
                }
                for(int roll=0;roll<8;roll++){
                    float x=(roll%2==0?-34f:34f),z=center-28f+(roll/2)*16f;
                    g.cube(x,1.2f,z,2.8f,2.4f,2.8f,.31f,.37f,.39f,1);
                    g.cubeRotated(x,1.2f,z,2.2f,.16f,.16f,spin,.70f,.54f,.30f,1);
                }
            }else if(sector==7){
                // Logistics: loading docks, freight rails and cargo transfer platforms.
                for(int rail=-1;rail<=1;rail+=2){g.cube(rail*5f,.18f,center,.28f,.30f,70f,.48f,.53f,.54f,1);}
                for(int dock=0;dock<5;dock++){float x=-28f+dock*14f;g.cube(x,2.0f,center-22f,8f,4f,10f,.20f,.27f,.30f,1);g.cube(x,4.1f,center-22f,7.2f,.18f,9.2f,.40f,.47f,.48f,1);g.cube(x,1.0f,center+18f,5f,2f,5f,.34f,.28f,.19f,1);}
                g.cube(0,2.4f,center+27f,20f,4.8f,8f,.12f,.18f,.21f,1);
            }else if(sector==8){
                // Underground research: isolated observation chambers and specimen pods.
                for(int pod=0;pod<6;pod++){float x=(pod%2==0?-24f:24f),z=center-25f+(pod/2)*22f;g.cube(x,3.4f,z,7f,6.8f,7f,.10f,.25f,.30f,1);g.cube(x,3.4f,z-3.65f,5.5f,5.4f,.16f,.12f,.52f,.60f,1);g.cube(x,6.9f,z,7.5f,.28f,7.5f,.34f,.42f,.44f,1);}
                g.cube(0,1.5f,center+20f,14f,3f,9f,.18f,.24f,.28f,1);
            }else if(sector==9){
                // Medical archive: records cabinets, examination beds and sealed wards.
                for(int cabinet=0;cabinet<6;cabinet++){float x=-30f+cabinet*12f;g.cube(x,2.2f,center-18f,5f,4.4f,2f,.32f,.39f,.40f,1);g.cube(x,4.45f,center-18f,4.6f,.12f,1.8f,.55f,.40f,.22f,1);}
                for(int bed=0;bed<3;bed++){float x=-18f+bed*18f;g.cube(x,.72f,center+12f,3.4f,.28f,7f,.72f,.75f,.72f,1);g.cube(x,1.35f,center+9f,3.4f,1.0f,.25f,.38f,.43f,.45f,1);}
            }else if(sector==10){
                // Industrial core: heat exchangers, turbine housings and control dais.
                for(int furnace=0;furnace<4;furnace++){float x=-24f+furnace*16f;g.cube(x,4.5f,center-20f,8f,9f,10f,.07f,.10f,.12f,1);g.cube(x,4.5f,center-14.8f,4f,4.5f,.18f,.72f,.20f,.08f,1);g.cube(x,10f,center-20f,2.4f,2f,2.4f,.34f,.40f,.42f,1);}
                g.cube(0,1.2f,center+20f,24f,2.4f,10f,.17f,.22f,.24f,1);
            }else if(sector==11){
                // Prototype facility: containment cells around a restricted central spine.
                for(int cell=0;cell<5;cell++){float x=-30f+cell*15f;g.cube(x,4f,center-20f,10f,8f,18f,.09f,.14f,.17f,1);g.cube(x,4f,center-10.6f,7.5f,5.6f,.16f,.12f,.38f,.44f,1);g.cube(x,8.3f,center-20f,10.4f,.22f,18.4f,.31f,.38f,.40f,1);}
                g.cube(0,6f,center+20f,34f,12f,1f,.11f,.16f,.18f,1);
            }
            FactorySectorSet.draw(g,sector,center,t,spin,pulse,chaseSteps);
            g.drawSectorArchitecture(sector,center);
        }
        // Eighty separately modeled Blender props, placed across twelve connected districts.
        for(int id=0;id<80;id++){
            int sector=(id*12)/80;
            int slot=id%12;
            float side=(slot%2==0)?-1f:1f;
            float x=side*(18f+(slot/2%3)*5.5f);
            float z=-88f-sector*80f-(slot/6)*31f-(slot%3)*3.5f;
            if(Math.abs(z-playerZ)>112f)continue;
            float scale=(id%10==0)?1.25f:.88f+(id%4)*.08f;
            g.drawFactoryAsset(id,x,.85f,z,scale,(id*37)%360);
        }
        // Additional independent production groups: characters, articulated toys,
        // furniture, set dressing, special machines and sector architecture.
        for(int id=0;id<120;id++){
            int sector=(id*12)/120;
            int slot=id%12;
            float side=(slot%2==0)?1f:-1f;
            float x=side*(13.5f+(slot/2%3)*6.0f);
            float z=-96f-sector*80f-(slot/6)*28f-(slot%3)*4.2f;
            if(Math.abs(z-playerZ)>112f)continue;
            float scale=(id<12)?1.0f:(id>=104?1.35f:.82f+(id%5)*.09f);
            g.drawProductionAsset(id,x,.02f,z,scale,(id*29)%360);
        }
    }

    /** Enclosed service room with a 4.2m doorway facing the central corridor. */
    private static void roomModule(GameRenderer g,float x,float z,float width,float depth,float r,float gr,float b){
        g.cube(x,-.02f,z,width,.20f,depth,r*.78f,gr*.78f,b*.78f,1);
        g.cube(x,6.25f,z,width,.20f,depth,r*.55f,gr*.55f,b*.55f,1);
        g.cube(x-width*.5f,3.1f,z,.22f,6.2f,depth,r,gr,b,1);
        g.cube(x+width*.5f,3.1f,z,.22f,6.2f,depth,r,gr,b,1);
        g.cube(x,3.1f,z-depth*.5f,width,6.2f,.22f,r,gr,b,1);
        g.cube(x,3.1f,z+depth*.5f,width,6.2f,.22f,r,gr,b,1);
        float inner=x<0?x+width*.5f:x-width*.5f;
        float segment=(depth-4.2f)*.5f;
        float offset=(4.2f+segment)*.5f;
        g.cube(inner,3.1f,z-offset,.22f,6.2f,segment,r,gr,b,1);
        g.cube(inner,3.1f,z+offset,.22f,6.2f,segment,r,gr,b,1);
        // Door header and industrial frame identify the room entrance without floating markers.
        g.cube(inner,5.95f,z,.32f,.28f,4.5f,.34f,.42f,.44f,1);
        g.cube(inner,3.0f,z-2.18f,.32f,6.0f,.18f,.34f,.42f,.44f,1);
        g.cube(inner,3.0f,z+2.18f,.32f,6.0f,.18f,.34f,.42f,.44f,1);
    }

    static boolean isWalkable(float x,float z) {
        if(z>-5.0f && z<=4.35f) return Math.abs(x)<3.75f;
        if(z>=-9.0f && z<=-5.0f) return Math.abs(x)<3.8f;
        if(z>-13.2f && z<-9.0f) return x>1.7f && x<4.8f;
        if(z<=-13.2f && z>-30.5f) return Math.abs(x)<3.3f;
        if(z<=-30.5f && z>-57.5f) return Math.abs(x)<10.0f;
        if(z<=-57.5f && z>-60.0f) return Math.abs(x)<2.9f;
        if(z<=-60.0f && z>-79.2f) return Math.abs(x)<7.5f;
        if(z<=-79.2f && z>-81.2f) return Math.abs(x)<2.3f;
        if(z<=-81.2f && z>=-1040f) {
            if(Math.abs(x)>36.0f) return false;
            float offset=(-z-80f)%80f;
            if(offset<1.2f || offset>78.8f) return Math.abs(x)<7.5f;
            int sector=Math.max(0,Math.min(11,(int)Math.floor((-z-80f)/80f)));
            float center=-120f-sector*80f;
            float doorZ=center+8f;
            // The two side-room partitions have one real doorway each.
            if(Math.abs(Math.abs(x)-19f)<.42f && Math.abs(z-doorZ)>2.55f) return false;
            if((Math.abs(z-(center-3f))<.42f || Math.abs(z-(center+19f))<.42f)
                    && Math.abs(x)>19f && Math.abs(x)<37f) return false;
            // Keep the player out of the large machine housings and support columns.
            for(int side=-1;side<=1;side+=2) {
                for(int machine=0;machine<3;machine++) {
                    float mx=side*(18f+machine*8f);
                    float mz=center-17f+machine*17f;
                    if(Math.abs(x-mx)<3.0f && Math.abs(z-mz)<3.35f) return false;
                }
            }
            if(Math.abs(Math.abs(x)-34f)<.42f && Math.abs(z-center)<35f) return false;
            // Cargo crates on the opposite side are solid; keep their stack footprint collidable.
            float storageSide=sector%2==0?1f:-1f;
            for(int row=0;row<2;row++) for(int col=0;col<3;col++) {
                float bx=storageSide*28f+(col-1)*2f;
                float bz=center+(row*4.2f-2f);
                if(Math.abs(x-bx)<.98f && Math.abs(z-bz)<.98f) return false;
            }
            return true;
        }
        return false;
    }

    /** Camera floor offset for the Blender-built nine-step service stairs and landing. */
    static float floorHeight(float x,float z) {
        if(z>-81.2f || z<-1040f) return 0f;
        int sector=Math.max(0,Math.min(11,(int)Math.floor((-z-80f)/80f)));
        float center=-120f-sector*80f;
        float side=sector%2==0?-1f:1f;
        float localZ=z-(center+8.5f);
        if(Math.abs(x-side*28f)<=2.30f && localZ>=0f && localZ<=7.92f)
            return Math.max(0f,Math.min(2.4f,localZ/7.92f*2.4f));
        if(Math.abs(x-side*28f)<=2.80f && z>=center+16.0f && z<=center+19.4f)
            return 2.4f;
        return 0f;
    }

    private static void room(GameRenderer g,float x,float z,float width,float depth,float r,float gr,float b,boolean left){
        g.cube(x,-.16f,z,width,.24f,depth,r*.85f,gr*.85f,b*.85f,1);
        g.cube(x,4.2f,z,width,.18f,depth,r*.55f,gr*.55f,b*.55f,1);
        float outer=left?x-width/2:x+width/2;
        float inner=left?x+width/2:x-width/2;
        g.cube(outer,2f,z,.16f,4f,depth,r,gr,b,1);
        // Two wall sections leave a real doorway into the maintenance room.
        g.cube(inner,2f,z-2.75f,.16f,4f,2.5f,r,gr,b,1);
        g.cube(inner,2f,z+2.75f,.16f,4f,2.5f,r,gr,b,1);
        g.cube(x,2f,z-depth/2,width,4f,.16f,r,gr,b,1);
    }
}

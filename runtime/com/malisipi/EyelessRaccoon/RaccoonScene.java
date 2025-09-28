package com.malisipi.EyelessRaccoon;

import android.content.Context;
import android.util.SparseArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

class SortByZIndex implements Comparator {
    static SortByZIndex singleton = null;
    long getZIndexOfCoreNode(RaccoonCoreNode codeNode){
        if(codeNode.isScene()){
            return ((RaccoonScene)codeNode).zIndex;
        } // else
        return ((RaccoonObject)codeNode).zIndex;
    }
    @Override
    public int compare(Object obj1, Object obj2) {
        RaccoonCoreNode raccoonCore1 = (RaccoonCoreNode)obj1;
        RaccoonCoreNode raccoonCore2 = (RaccoonCoreNode)obj2;
        long zIndex1 = getZIndexOfCoreNode(raccoonCore1);
        long zIndex2 = getZIndexOfCoreNode(raccoonCore2);
        if(zIndex1 == zIndex2) return 0;
        if(zIndex1 > zIndex2) return 1;
        // zIndex1 < zIndex2
        return -1;
    }
    SortByZIndex(){
        singleton = this;
    }
}

public class RaccoonScene implements RaccoonCoreNode {
    public ArrayList<RaccoonCoreNode> objects = new ArrayList<>();
    public int backgroundColor = 0x000000;
    public float[] position = {0.f, 0.f}; // vec2float; only used child scenes, not main parent
    public boolean enabled = true; // only used child scenes, not main parent
    public long zIndex = 0;

    public boolean isScene(){
        return true;
    }

    public RaccoonScene(){
        if(SortByZIndex.singleton == null) new SortByZIndex();
    }

    public void initialize(){
        // Initialize variables, objects, textures etc. here
        // Important Note:
        //   Don't use constructor for main scenes, GPU may not ready and may cause issues
        //   Still not recommend to using constructor for sub scenes however it shouldn't cause issues
        //     if called inside constructor of main scene or event chain that triggered by main scene (after called initialize function of main scene)
    }

    int whichIterate = 0;
    public void renderIterate(Context context, RaccoonGLRenderer glRenderer, float offsetX, float offsetY){
        // TODO: Sort only zIndex changed any object
        if(whichIterate%30 == 0) Collections.sort(objects, SortByZIndex.singleton);
        whichIterate = (whichIterate+1)%30;
        for(int object_index = 0; object_index < objects.size(); object_index++) {
            RaccoonCoreNode object = objects.get(object_index);
            if(object == null) continue; // If object removed from different thread
            if(object.isScene()){
                RaccoonScene childScene = (RaccoonScene)object;
                if(childScene.enabled) {
                    childScene.renderIterate(context, glRenderer, offsetX + childScene.position[0], offsetY + childScene.position[1]);
                };
            } else {
                glRenderer.renderObject((RaccoonObject)object, offsetX, offsetY);
            };
        };
    }

    public static SparseArray<RaccoonObject> activelyTouchedObjects = new SparseArray<>();

    public boolean sceneTouchStart(long ms, int id, float x, float y){
        return false;
    };
    public boolean sceneTouchMotion(long ms, int id, float x, float y){
        return false;
    };
    public boolean sceneTouchEnd(long ms, int id, float x, float y){
        return false;
    };
    public ArrayList<RaccoonObject> getObjectsUnderPoint(float x, float y, boolean justOne, boolean onlyThisScene, float offsetX, float offsetY){
        ArrayList<RaccoonObject> objectsUnderPoint = new ArrayList<>();
        int objectsSize = objects.size();

        for(int objectIndex = objectsSize-1; objectIndex >= 0; objectIndex--) {
            RaccoonCoreNode coreNode = objects.get(objectIndex);
            if(coreNode == null) continue; // If object removed from different thread
            if(!coreNode.isScene()){
                RaccoonObject object = (RaccoonObject)coreNode;
                if(object.enabled && object.position[0] + offsetX <= x && object.position[0] + object.size[0] + offsetX >= x && object.position[1] + offsetY <= y && object.position[1] + object.size[1] + offsetY >= y) {
                    objectsUnderPoint.add(object);
                    if(justOne) return objectsUnderPoint;
                };
            } else if(onlyThisScene) {
                RaccoonScene scene = (RaccoonScene)coreNode;
                if(scene.enabled) {
                    ArrayList<RaccoonObject> subObjects = getObjectsUnderPoint(x, y, justOne, false,offsetX + scene.position[0], offsetY + scene.position[1]);
                    if(justOne){
                        return new ArrayList<>(){{
                            add(objectsUnderPoint.get(0));
                        }};
                    } else {
                        objectsUnderPoint.addAll(subObjects);
                    }
                }
            };
        };
        return objectsUnderPoint;
    }
    public ArrayList<RaccoonObject> getObjectsUnderPoint(float x, float y, boolean onlyThisScene){
        return getObjectsUnderPoint(x, y, true, onlyThisScene,0,0);
    }
    public RaccoonObject getObjectUnderPoint(float x, float y, boolean onlyThisScene){
        return getObjectsUnderPoint(x, y, false, onlyThisScene, 0,0).get(0);
    }
    public boolean processTouchStart(long ms, int id, float x, float y, float offsetX, float offsetY){
        activelyTouchedObjects.put(id, null); // Clear previous touch object, it's required to be ensure not passed wrongly events when end event is blocked (by navigation etc.)
        if(sceneTouchStart(ms, id, x, y)) return true; 

        int objectsSize = objects.size();
        for(int objectIndex = objectsSize-1; objectIndex >= 0; objectIndex--) {
            RaccoonCoreNode coreNode = objects.get(objectIndex);
            if(coreNode == null) continue; // If object removed from different thread
            if(!coreNode.isScene()){
                RaccoonObject object = (RaccoonObject)coreNode;
                if(object.enabled && object.interactionsEnabled && object.position[0] + offsetX <= x && object.position[0] + object.size[0] + offsetX >= x && object.position[1] + offsetY <= y && object.position[1] + object.size[1] + offsetY >= y) {
                    object.click(ms, x - object.position[0] - offsetX, y - object.position[1] - offsetY);
                    activelyTouchedObjects.put(id, object);
                    object.touchStart(ms, id, x, y);
                    return true;
                };
            } else {
                RaccoonScene scene = (RaccoonScene)coreNode;
                if(scene.enabled) {
                    boolean result = scene.processTouchStart(ms, id, x, y, offsetX + scene.position[0], offsetY + scene.position[1]);
                    if (result) return true;
                }
            };
        };
        return false;
    }
    public void processTouchMotion(long ms, int id, float x, float y){
        if(sceneTouchMotion(ms, id, x, y)) return;
        RaccoonObject object = activelyTouchedObjects.get(id);
        if(object != null) object.touchMotion(ms, id, x, y);
    }
    public void processTouchEnd(long ms, int id, float x, float y){
        if(sceneTouchEnd(ms, id, x, y)) return;
        RaccoonObject object = activelyTouchedObjects.get(id);
        if(object != null) {
            object.touchEnd(ms, id, x, y);
            activelyTouchedObjects.put(id, null);
        }
    }
    public void update(double deltaTime){}
}

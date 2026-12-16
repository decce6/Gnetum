package me.decce.gnetum;

import me.decce.gnetum.util.AnyBooleanValue;
import me.decce.gnetum.util.TriStateBoolean;
//? >=1.21.10
import me.decce.gnetum.versioned.StatefulHudHandler;

public class CachedElement {
	public static final int RECORDED_TIME = 5;
    public TriStateBoolean enabled;
	transient int pass = 1;
	public transient boolean drewIntoCache;
	transient final double[] time = new double[RECORDED_TIME];
	transient final String name;
	private transient double timeBegin;
	private transient int timeIndex;

    public CachedElement(String name) {
        this(name, new TriStateBoolean(AnyBooleanValue.AUTO));
    }

    public CachedElement(String name, TriStateBoolean enabled) {
		this.name = name;
        this.enabled = enabled;
    }

	public void next() {
		if (++timeIndex >= RECORDED_TIME) {
			timeIndex = 0;
		}
	}

	public void begin() {
		timeBegin = Gnetum.time().get();
		Gnetum.currentElement = this;
		drewIntoCache = false;
	}

	public void end() {
		Gnetum.currentElement = null;
		var timeEnd = Gnetum.time().get();
		time[timeIndex] = timeEnd - timeBegin;
		if (isUncached()) {
			AutoDisable.excludeFromPass((long) ((timeEnd - timeBegin) * 1_000_000_000L));
		}
		next();
	}

	public boolean shouldRender() {
		if (!enabled.get()) {
			return true;
		}
		//? >=1.21.10
		if (drewIntoCache) StatefulHudHandler.reachedCachedElement();
		return Gnetum.pass == pass;
	}

	//? <=1.21.4{
	/*public boolean shouldRenderAsCached() {
		return enabled.get() && Gnetum.pass == pass;
	}

	public boolean shouldRenderAsUncached() {
		return !enabled.get();
	}
	*///? }

	public boolean isUncached() {
		return !enabled.get();
	}
}

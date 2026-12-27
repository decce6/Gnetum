//? >=1.21.10 {
package me.decce.gnetum;

import com.mojang.blaze3d.vertex.VertexConsumer;

public class TileTrackingVertexConsumer implements VertexConsumer {
	private VertexConsumer delegate;
	private float minX;
	private float minY;
	private float maxX;
	private float maxY;

	public VertexConsumer begin(VertexConsumer delegate) {
		this.delegate = delegate;
		minX = Float.POSITIVE_INFINITY;
		minY = Float.POSITIVE_INFINITY;
		maxX = Float.NEGATIVE_INFINITY;
		maxY = Float.NEGATIVE_INFINITY;
		return this;
	}

	public void end(Framebuffers framebuffers) {
		delegate = null;
		if (minX > maxX || minY > maxY) {
			return;
		}
		int x0 = (int) Math.floor(minX);
		int y0 = (int) Math.floor(minY);
		framebuffers.markTiles(x0, y0, (int) Math.ceil(maxX) - x0, (int) Math.ceil(maxY) - y0);
	}

	@Override
	public VertexConsumer addVertex(float x, float y, float z) {
		minX = Math.min(minX, x);
		minY = Math.min(minY, y);
		maxX = Math.max(maxX, x);
		maxY = Math.max(maxY, y);
		delegate.addVertex(x, y, z);
		return this;
	}

	@Override
	public VertexConsumer setColor(int r, int g, int b, int a) {
		delegate.setColor(r, g, b, a);
		return this;
	}

	@Override
	public VertexConsumer setColor(int color) {
		delegate.setColor(color);
		return this;
	}

	@Override
	public VertexConsumer setUv(float u, float v) {
		delegate.setUv(u, v);
		return this;
	}

	@Override
	public VertexConsumer setUv1(int u, int v) {
		delegate.setUv1(u, v);
		return this;
	}

	@Override
	public VertexConsumer setUv2(int u, int v) {
		delegate.setUv2(u, v);
		return this;
	}

	//? >=26.3 {
	/*@Override
	public VertexConsumer setUv3(float u, float v) {
		delegate.setUv3(u, v);
		return this;
	}
	*///? }

	@Override
	public VertexConsumer setNormal(float x, float y, float z) {
		delegate.setNormal(x, y, z);
		return this;
	}

	//? >=1.21.11 {
	@Override
	public VertexConsumer setLineWidth(float width) {
		delegate.setLineWidth(width);
		return this;
	}
	//? }
}
//? }

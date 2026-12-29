package dama;

import java.awt.image.RGBImageFilter;

// $VF: renamed from: e
final class HalfTransparentFilter extends RGBImageFilter {
	@Override
	public final int filterRGB(int x, int y, int rgb) {
		return rgb & 2147483647;
	}
}

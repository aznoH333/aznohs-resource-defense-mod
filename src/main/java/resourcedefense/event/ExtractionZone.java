package resourcedefense.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import resourcedefense.extractor.ExtractorTier;

public record ExtractionZone(BlockPos extractorPos, int sizeX, int sizeY, int sizeZ) {
	public static ExtractionZone of(BlockPos extractorPos, ExtractorTier tier) {
		return new ExtractionZone(extractorPos, tier.zoneSizeX(), tier.zoneSizeY(), tier.zoneSizeZ());
	}

	public int minX() {
		return this.extractorPos.getX() - this.sizeX / 2;
	}

	public int minY() {
		return this.extractorPos.getY() - this.sizeY / 2;
	}

	public int minZ() {
		return this.extractorPos.getZ() - this.sizeZ / 2;
	}

	public int maxX() {
		return this.minX() + this.sizeX;
	}

	public int maxY() {
		return this.minY() + this.sizeY;
	}

	public int maxZ() {
		return this.minZ() + this.sizeZ;
	}

	public AABB aabb() {
		return new AABB(this.minX(), this.minY(), this.minZ(), this.maxX(), this.maxY(), this.maxZ());
	}

	public boolean contains(BlockPos pos) {
		return pos.getX() >= this.minX() && pos.getX() < this.maxX()
			&& pos.getY() >= this.minY() && pos.getY() < this.maxY()
			&& pos.getZ() >= this.minZ() && pos.getZ() < this.maxZ();
	}

	public boolean contains(Vec3 pos) {
		return this.contains(pos.x, pos.y, pos.z);
	}

	public boolean contains(double x, double y, double z) {
		return x >= this.minX() && x < this.maxX()
			&& y >= this.minY() && y < this.maxY()
			&& z >= this.minZ() && z < this.maxZ();
	}

	public boolean wouldLeave(Vec3 nextPos) {
		return !this.contains(nextPos);
	}

	public boolean isOnBoundary(BlockPos pos) {
		if (!this.contains(pos)) {
			return false;
		}
		return pos.getX() == this.minX() || pos.getX() == this.maxX() - 1
			|| pos.getY() == this.minY() || pos.getY() == this.maxY() - 1
			|| pos.getZ() == this.minZ() || pos.getZ() == this.maxZ() - 1;
	}
}

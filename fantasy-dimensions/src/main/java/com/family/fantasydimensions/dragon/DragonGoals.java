package com.family.fantasydimensions.dragon;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** AI goals used by {@link DragonEntity}. */
public final class DragonGoals {
	private DragonGoals() {
	}

	/** Breathes the element at targets that are in range but not close enough to bite. */
	public static class BreathAttackGoal extends Goal {
		private final DragonEntity dragon;
		private int cooldown;

		public BreathAttackGoal(DragonEntity dragon) {
			this.dragon = dragon;
			setFlags(EnumSet.of(Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = dragon.getTarget();
			if (target == null || !target.isAlive() || dragon.getControllingPassenger() != null || dragon.isOrderedToSit()) {
				return false;
			}
			if (--cooldown > 0 || dragon.stamina() < DragonEntity.MAX_STAMINA / 3) {
				return false;
			}
			double d = dragon.distanceTo(target);
			return d > dragon.getBbWidth() + 1.5 && d < dragon.breathRange() && dragon.hasLineOfSight(target);
		}

		@Override
		public void start() {
			dragon.startBreath(30 + 10 * dragon.stage().ordinal());
			cooldown = 60 + dragon.getRandom().nextInt(60);
		}

		@Override
		public boolean canContinueToUse() {
			return dragon.isBreathing() && dragon.getTarget() != null && dragon.getTarget().isAlive();
		}

		@Override
		public void tick() {
			LivingEntity target = dragon.getTarget();
			if (target != null) {
				dragon.getLookControl().setLookAt(target, 30F, 30F);
			}
		}

		@Override
		public void stop() {
			dragon.setBreathing(false);
		}
	}

	/** Normal following, but only when ordered to follow. */
	public static class OrderedFollowOwnerGoal extends FollowOwnerGoal {
		private final DragonEntity dragon;

		public OrderedFollowOwnerGoal(DragonEntity dragon, double speed, float start, float stop) {
			super(dragon, speed, start, stop);
			this.dragon = dragon;
		}

		@Override
		public boolean canUse() {
			return dragon.order() == DragonOrder.FOLLOW && dragon.flightTarget() == null && super.canUse();
		}
	}

	/**
	 * Adult dragons take to the sky to keep up with an owner who is far away or high above (flying, on
	 * another island), and land again next to them.
	 */
	public static class FlyToOwnerGoal extends Goal {
		private final DragonEntity dragon;
		private LivingEntity owner;
		private int ticks;

		public FlyToOwnerGoal(DragonEntity dragon) {
			this.dragon = dragon;
			setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			if (!dragon.stage().canFly() || dragon.order() != DragonOrder.FOLLOW || dragon.isVehicle() || dragon.isLeashed()) {
				return false;
			}
			LivingEntity o = dragon.getOwner();
			if (o == null || o.level() != dragon.level() || o.isSpectator()) {
				return false;
			}
			double dy = o.getY() - dragon.getY();
			double dist = dragon.distanceTo(o);
			if (dist > 22 || dy > 6 || (!o.onGround() && dy > 2 && dist > 8)) {
				owner = o;
				return true;
			}
			return false;
		}

		@Override
		public void start() {
			ticks = 0;
			dragon.getNavigation().stop();
			dragon.setFlightTarget(dragon.position().add(0, 3, 0));
		}

		@Override
		public boolean canContinueToUse() {
			if (owner == null || !owner.isAlive() || owner.level() != dragon.level() || dragon.isVehicle()) {
				return false;
			}
			// land once close and the owner stands on something
			return !(dragon.distanceTo(owner) < 7 && owner.onGround() && ticks > 40);
		}

		@Override
		public void tick() {
			ticks++;
			double side = Math.sin(ticks * 0.05) * 3;
			Vec3 above = owner.position().add(side, 4 + owner.getBbHeight(), Math.cos(ticks * 0.05) * 3);
			dragon.setFlightTarget(above);
			if (dragon.distanceTo(owner) > 64) {
				dragon.tryToTeleportToOwner();
			}
		}

		@Override
		public void stop() {
			dragon.setFlightTarget(null);
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}
	}

	/** Adults left roaming sometimes circle their home in the sky. */
	public static class SkyRoamGoal extends Goal {
		private final DragonEntity dragon;
		private int ticks;
		private int duration;
		private double phase;

		public SkyRoamGoal(DragonEntity dragon) {
			this.dragon = dragon;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			boolean roaming = !dragon.isTame() || dragon.order() == DragonOrder.WANDER;
			return roaming && dragon.stage().canFly() && !dragon.isVehicle() && dragon.getTarget() == null
				&& !dragon.flightOnCooldown() && dragon.getRandom().nextInt(400) == 0;
		}

		@Override
		public void start() {
			ticks = 0;
			duration = 300 + dragon.getRandom().nextInt(400);
			phase = dragon.getRandom().nextDouble() * Math.PI * 2;
		}

		@Override
		public boolean canContinueToUse() {
			return ticks < duration + 200 && dragon.getTarget() == null && !dragon.isVehicle();
		}

		@Override
		public void tick() {
			ticks++;
			BlockPos home = dragon.hasHome() ? dragon.getHomePosition() : dragon.blockPosition();
			if (ticks < duration) {
				double a = phase + ticks * 0.012;
				double r = 18;
				int ground = dragon.level().getHeight(Heightmap.Types.MOTION_BLOCKING, home.getX(), home.getZ());
				dragon.setFlightTarget(new Vec3(home.getX() + Math.cos(a) * r, Math.max(ground, home.getY()) + 16 + Math.sin(a * 3) * 4,
					home.getZ() + Math.sin(a) * r));
			} else {
				int ground = dragon.level().getHeight(Heightmap.Types.MOTION_BLOCKING, home.getX(), home.getZ());
				dragon.setFlightTarget(new Vec3(home.getX() + 0.5, ground + 0.5, home.getZ() + 0.5));
				if (dragon.onGround() || dragon.position().distanceTo(Vec3.atBottomCenterOf(home).with(net.minecraft.core.Direction.Axis.Y, ground)) < 2) {
					ticks = duration + 200;
				}
			}
		}

		@Override
		public void stop() {
			dragon.setFlightTarget(null);
			dragon.startFlightCooldown(600);
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}
	}

	/** Wanders, staying near its guard / gather / roam spot when it has one. */
	public static class HomeStrollGoal extends WaterAvoidingRandomStrollGoal {
		private final DragonEntity dragon;

		public HomeStrollGoal(DragonEntity dragon, double speed) {
			super(dragon, speed);
			this.dragon = dragon;
		}

		@Override
		public boolean canUse() {
			return (!dragon.isTame() || dragon.order() != DragonOrder.FOLLOW) && dragon.flightTarget() == null && super.canUse();
		}
	}

	/** Picks up dropped items near its home and keeps them in its bag. */
	public static class GatherItemsGoal extends Goal {
		private final DragonEntity dragon;
		private ItemEntity target;
		private int searchCooldown;

		public GatherItemsGoal(DragonEntity dragon) {
			this.dragon = dragon;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (dragon.order() != DragonOrder.GATHER || dragon.isVehicle() || bagFull()) {
				return false;
			}
			if (--searchCooldown > 0) {
				return false;
			}
			searchCooldown = 20;
			BlockPos home = dragon.hasHome() ? dragon.getHomePosition() : dragon.blockPosition();
			List<ItemEntity> items = dragon.level().getEntitiesOfClass(ItemEntity.class,
				new net.minecraft.world.phys.AABB(home).inflate(14, 6, 14), e -> e.isAlive() && !e.hasPickUpDelay() && canFit(e.getItem()));
			target = items.stream().min(Comparator.comparingDouble(dragon::distanceToSqr)).orElse(null);
			return target != null;
		}

		private boolean bagFull() {
			Container bag = dragon.bag();
			for (int i = 0; i < bag.getContainerSize(); i++) {
				if (bag.getItem(i).isEmpty()) {
					return false;
				}
			}
			return true;
		}

		private boolean canFit(ItemStack stack) {
			return ((net.minecraft.world.SimpleContainer) dragon.bag()).canAddItem(stack);
		}

		@Override
		public void start() {
			dragon.getNavigation().moveTo(target, 1.1);
		}

		@Override
		public boolean canContinueToUse() {
			return target != null && target.isAlive() && dragon.order() == DragonOrder.GATHER && !dragon.getNavigation().isDone();
		}

		@Override
		public void tick() {
			if (target == null) {
				return;
			}
			if (dragon.distanceToSqr(target) < Math.pow(1.5 + dragon.getBbWidth(), 2)) {
				ItemStack rest = ((net.minecraft.world.SimpleContainer) dragon.bag()).addItem(target.getItem().copy());
				if (rest.isEmpty()) {
					target.discard();
				} else {
					target.setItem(rest);
				}
				dragon.playSound(net.minecraft.sounds.SoundEvents.ITEM_PICKUP, 0.4F, 0.8F);
				target = null;
			} else if (dragon.tickCount % 10 == 0) {
				dragon.getNavigation().moveTo(target, 1.1);
			}
		}
	}

	/**
	 * Carries the bag's contents to the linked chest (set with a Dragon Whistle), or, if none is linked, to the
	 * owner's inventory when they are close.
	 */
	public static class DeliverItemsGoal extends Goal {
		private final DragonEntity dragon;
		private int cooldown;

		public DeliverItemsGoal(DragonEntity dragon) {
			this.dragon = dragon;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		private int carried() {
			int n = 0;
			Container bag = dragon.bag();
			for (int i = 0; i < bag.getContainerSize(); i++) {
				if (!bag.getItem(i).isEmpty()) {
					n++;
				}
			}
			return n;
		}

		@Override
		public boolean canUse() {
			if (dragon.isVehicle() || --cooldown > 0) {
				return false;
			}
			cooldown = 40;
			if (carried() == 0) {
				return false;
			}
			if (dragon.order() == DragonOrder.GATHER) {
				return dragon.deliveryPos() != null && (carried() >= 6 || dragon.getRandom().nextInt(6) == 0);
			}
			return dragon.order() == DragonOrder.FOLLOW && dragon.getOwner() instanceof Player p && dragon.distanceTo(p) < 6;
		}

		@Override
		public void start() {
			BlockPos pos = dragon.deliveryPos();
			if (dragon.order() == DragonOrder.GATHER && pos != null) {
				dragon.getNavigation().moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.1);
			}
		}

		@Override
		public boolean canContinueToUse() {
			return carried() > 0 && !dragon.getNavigation().isDone();
		}

		@Override
		public void tick() {
			if (dragon.order() == DragonOrder.FOLLOW && dragon.getOwner() instanceof Player p) {
				Container bag = dragon.bag();
				for (int i = 0; i < bag.getContainerSize(); i++) {
					ItemStack s = bag.getItem(i);
					if (!s.isEmpty()) {
						p.getInventory().add(s);
						bag.setItem(i, s.isEmpty() ? ItemStack.EMPTY : s);
					}
				}
				dragon.playSound(net.minecraft.sounds.SoundEvents.ITEM_PICKUP, 0.6F, 1.2F);
				return;
			}
			BlockPos pos = dragon.deliveryPos();
			if (pos == null) {
				return;
			}
			if (dragon.distanceToSqr(Vec3.atCenterOf(pos)) < Math.pow(2.5 + dragon.getBbWidth(), 2)) {
				BlockEntity be = dragon.level().getBlockEntity(pos);
				if (be instanceof Container chest) {
					deposit(dragon.bag(), chest);
					be.setChanged();
					dragon.playSound(net.minecraft.sounds.SoundEvents.CHEST_CLOSE, 0.5F, 1.0F);
				} else {
					dragon.setDeliveryPos(null);
				}
				dragon.getNavigation().stop();
			}
		}

		@Override
		public void stop() {
			cooldown = 100;
		}

		static void deposit(Container from, Container to) {
			for (int i = 0; i < from.getContainerSize(); i++) {
				ItemStack s = from.getItem(i);
				if (s.isEmpty()) {
					continue;
				}
				for (int j = 0; j < to.getContainerSize() && !s.isEmpty(); j++) {
					if (!to.canPlaceItem(j, s)) {
						continue;
					}
					ItemStack t = to.getItem(j);
					if (t.isEmpty()) {
						to.setItem(j, s.copy());
						s.setCount(0);
					} else if (ItemStack.isSameItemSameComponents(t, s) && t.getCount() < t.getMaxStackSize()) {
						int move = Math.min(s.getCount(), t.getMaxStackSize() - t.getCount());
						t.grow(move);
						s.shrink(move);
					}
				}
				from.setItem(i, s.isEmpty() ? ItemStack.EMPTY : s);
			}
		}
	}
}

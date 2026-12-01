package dynamicswordskills.util;

import java.lang.reflect.Method;

import cpw.mods.fml.common.Loader;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public final class InfinitySwordHelper {

	private static final String MODID = "Avaritia";

	private static final String SWORD_CLASS = "fox.spiteful.avaritia.items.tools.ItemSwordInfinity";

	private static final String AVE_KILL_CLASS = "com.lkust.avaritiaexpanded.compat.InfinitySweepKill";

	private static final String[] HIT_ENTITY_NAMES = { "func_77644_a", "hitEntity" };

	private static boolean aveResolved;

	private static Method aveKillMethod;

	private static boolean hitResolved;

	private static Method hitEntityMethod;

	private InfinitySwordHelper() {}

	public static boolean isInfinitySword(EntityLivingBase holder) {
		return holder != null && isInfinitySword(holder.getHeldItem());
	}

	public static boolean isInfinitySword(ItemStack stack) {
		return stack != null && stack.getItem() != null
			&& stack.getItem().getClass().getName().equals(SWORD_CLASS);
	}

	public static boolean killIfInfinity(EntityLivingBase attacker, EntityLivingBase victim) {
		if (attacker == null || victim == null || !victim.isEntityAlive()) {
			return false;
		}
		ItemStack stack = attacker.getHeldItem();
		if (!isInfinitySword(stack)) {
			return false;
		}
		return kill(stack, victim, attacker);
	}

	private static boolean kill(ItemStack stack, EntityLivingBase victim, EntityLivingBase attacker) {
		if (attacker instanceof EntityPlayer) {
			Method ave = resolveAve();
			if (ave != null) {
				try {
					ave.invoke(null, attacker, victim);
					return true;
				} catch (Throwable t) {
					aveKillMethod = null;
				}
			}
		}
		Method method = resolveHitEntity();
		if (method == null) {
			return false;
		}
		try {
			method.invoke(stack.getItem(), stack, victim, attacker);
			return true;
		} catch (Throwable t) {
			hitEntityMethod = null;
			return false;
		}
	}

	private static Method resolveAve() {
		if (!aveResolved) {
			aveResolved = true;
			try {
				aveKillMethod = Class.forName(AVE_KILL_CLASS)
					.getMethod("kill", EntityPlayer.class, EntityLivingBase.class);
			} catch (Throwable t) {
				aveKillMethod = null;
			}
		}
		return aveKillMethod;
	}

	private static Method resolveHitEntity() {
		if (hitResolved) {
			return hitEntityMethod;
		}
		hitResolved = true;
		if (!Loader.isModLoaded(MODID)) {
			return null;
		}
		Class<?> sword;
		try {
			sword = Class.forName(SWORD_CLASS);
		} catch (Throwable t) {
			return null;
		}
		for (String name : HIT_ENTITY_NAMES) {
			try {
				hitEntityMethod = sword.getMethod(name, ItemStack.class, EntityLivingBase.class, EntityLivingBase.class);
				return hitEntityMethod;
			} catch (Throwable ignored) {
			}
		}
		return null;
	}
}

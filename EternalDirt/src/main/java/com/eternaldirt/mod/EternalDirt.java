package com.eternaldirt.mod;

import net.minecraft.init.SoundEvents;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.UUID;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.init.MobEffects;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = EternalDirt.MODID, name = "Eternal Dirt", version = "1.4.0", acceptedMinecraftVersions = "[1.12.2]")
@Mod.EventBusSubscriber
public class EternalDirt {
    public static final String MODID = "eternaldirt";
    public static Item helmet, chest, legs, boots, sword, shovel, pickaxe, axe, hoe, diamondStick;
    public static Item.ToolMaterial TOOL = EnumHelper.addToolMaterial("ETERNAL_DIRT", 4, Integer.MAX_VALUE, 80F, 1F, 100);
    private static final UUID ATTACK_DAMAGE_MODIFIER = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    private static final UUID ATTACK_SPEED_MODIFIER = UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");

    private static Multimap<String, AttributeModifier> combatAttributes(double damage, double speed) {
        Multimap<String, AttributeModifier> attributes = HashMultimap.create();
        attributes.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
                new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", damage, 0));
        attributes.put(SharedMonsterAttributes.ATTACK_SPEED.getName(),
                new AttributeModifier(ATTACK_SPEED_MODIFIER, "Weapon modifier", speed, 0));
        return attributes;
    }
    public static ItemArmor.ArmorMaterial ARMOR = EnumHelper.addArmorMaterial("ETERNAL_DIRT", MODID + ":eternal_dirt", 1000000, new int[]{40, 100, 80, 40}, 100, SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, 8.0F);

    @Mod.EventHandler public void init(FMLInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(this);
        recipes();
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "thrown_axe"), EntityThrownAxe.class, "thrown_axe", 1, this, 64, 10, true);
    }
    @Mod.EventBusSubscriber(modid = MODID)
    public static class Registry {
        @SubscribeEvent public static void items(RegistryEvent.Register<Item> e) {
            diamondStick = reg(e, new Item(), "diamond_stick");
            helmet = reg(e, new ItemArmor(ARMOR, 0, EntityEquipmentSlot.HEAD), "eternal_helmet");
            chest = reg(e, new ItemArmor(ARMOR, 0, EntityEquipmentSlot.CHEST), "eternal_chestplate");
            legs = reg(e, new ItemArmor(ARMOR, 0, EntityEquipmentSlot.LEGS), "eternal_leggings");
            boots = reg(e, new ItemArmor(ARMOR, 0, EntityEquipmentSlot.FEET), "eternal_boots");
            sword = reg(e, new ItemSword(TOOL) {
                @Override public int getItemEnchantability(){return 100;}
                @Override public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
                    return slot == EntityEquipmentSlot.MAINHAND ? combatAttributes(35.0D, -2.4D) : super.getAttributeModifiers(slot, stack);
                }
                @Override public void onCreated(ItemStack stack, World world, EntityPlayer player) {
                    stack.addEnchantment(net.minecraft.init.Enchantments.LOOTING, 50);
                }
            }, "eternal_sword");
            shovel = reg(e, new ItemSpade(TOOL) {
                @Override public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
                    return slot == EntityEquipmentSlot.MAINHAND ? combatAttributes(11.0D, -3.0D) : super.getAttributeModifiers(slot, stack);
                }
            }, "eternal_shovel");
            pickaxe = reg(e, new ItemPickaxe(TOOL) {
                @Override public int getItemEnchantability(){return 100;}
                @Override public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
                    return slot == EntityEquipmentSlot.MAINHAND ? combatAttributes(10.0D, -2.8D) : super.getAttributeModifiers(slot, stack);
                }
                @Override public void onCreated(ItemStack stack, World world, EntityPlayer player) {
                    stack.addEnchantment(net.minecraft.init.Enchantments.FORTUNE, 50);
                }
            }, "eternal_pickaxe");
            axe = reg(e, new ItemAxe(TOOL, 9.0F, -3.0F) {
                @Override public int getItemEnchantability(){return 100;}
                @Override public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
                    return slot == EntityEquipmentSlot.MAINHAND ? combatAttributes(45.0D, -3.0D) : super.getAttributeModifiers(slot, stack);
                }

                // Tree Feller: break connected log blocks when one log is mined.
                @Override
                public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, EntityPlayer player) {
                    World world = player.world;
                    if (world.isRemote) return true;
                    IBlockState startState = world.getBlockState(pos);
                    if (!(startState.getBlock() instanceof BlockLog)) return false;

                    java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<BlockPos>();
                    java.util.HashSet<BlockPos> visited = new java.util.HashSet<BlockPos>();
                    queue.add(pos);
                    visited.add(pos);
                    int broken = 0;
                    final int MAX_LOGS = 256;
                    final int MAX_DISTANCE = 32;

                    while (!queue.isEmpty() && broken < MAX_LOGS) {
                        BlockPos current = queue.removeFirst();
                        if (current.distanceSq(pos) > (double) MAX_DISTANCE * MAX_DISTANCE) continue;
                        IBlockState state = world.getBlockState(current);
                        Block block = state.getBlock();
                        if (!(block instanceof BlockLog)) continue;

                        net.minecraft.tileentity.TileEntity tile = world.getTileEntity(current);
                        block.harvestBlock(world, player, current, state, tile, stack);
                        world.setBlockToAir(current);
                        broken++;

                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dy = -1; dy <= 1; dy++) {
                                for (int dz = -1; dz <= 1; dz++) {
                                    if (dx == 0 && dy == 0 && dz == 0) continue;
                                    BlockPos next = current.add(dx, dy, dz);
                                    if (visited.add(next)) {
                                        IBlockState nextState = world.getBlockState(next);
                                        if (nextState.getBlock() instanceof BlockLog) queue.addLast(next);
                                    }
                                }
                            }
                        }
                    }
                    return true;
                }
            }, "eternal_axe");
            hoe = reg(e, new ItemHoe(TOOL) {
                @Override public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
                    return slot == EntityEquipmentSlot.MAINHAND ? combatAttributes(2.0D, -2.0D) : super.getAttributeModifiers(slot, stack);
                }
                @Override public ActionResult<ItemStack> onItemRightClick(World w, EntityPlayer p, EnumHand h) {
                    ItemStack s=p.getHeldItem(h);
                    if (p.isSneaking()) { if(!w.isRemote) growArea(w,p); return new ActionResult<>(EnumActionResult.SUCCESS,s); }
                    return super.onItemRightClick(w,p,h);
                }
            }, "eternal_hoe");
        }
        private static Item reg(RegistryEvent.Register<Item> e, Item i, String name) { i.setRegistryName(MODID,name); i.setUnlocalizedName(MODID+"."+name); i.setCreativeTab(CreativeTabs.COMBAT); e.getRegistry().register(i); return i; }
    }
    private static void recipes() {
        // Armor recipes: diamond armor occupies the specified slot; dirt fills the remaining pattern.
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID,"helmet"), null, new ItemStack(helmet),
                "DDD","DHD","   ", 'D', Blocks.DIRT, 'H', Items.DIAMOND_HELMET);
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID,"chest"), null, new ItemStack(chest),
                "DCD","DDD","DDD", 'D', Blocks.DIRT, 'C', Items.DIAMOND_CHESTPLATE);
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID,"legs"), null, new ItemStack(legs),
                "DDD","DLD","D D", 'D', Blocks.DIRT, 'L', Items.DIAMOND_LEGGINGS);
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID,"boots"), null, new ItemStack(boots),
                "   ","DBD","D D", 'D', Blocks.DIRT, 'B', Items.DIAMOND_BOOTS);

        // Two diamond blocks vertically craft four Diamond Sticks.
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID,"diamond_stick"), null, new ItemStack(diamondStick,4),
                "D","D", 'D', Blocks.DIAMOND_BLOCK);

        // Tool patterns remain the same as 1.3.0; Diamond Stick replaces ordinary sticks.
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID,"sword"),null,new ItemStack(sword),"D","D","S",'D',Blocks.DIRT,'S',diamondStick);
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID,"shovel"),null,new ItemStack(shovel),"D","S","S",'D',Blocks.DIRT,'S',diamondStick);
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID,"pickaxe"),null,new ItemStack(pickaxe),"DDD"," S "," S ",'D',Blocks.DIRT,'S',diamondStick);
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID,"axe"),null,new ItemStack(axe),"DD ","DS "," S ",'D',Blocks.DIRT,'S',diamondStick);
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID,"hoe"),null,new ItemStack(hoe),"DD "," S "," S ",'D',Blocks.DIRT,'S',diamondStick);
    }
    private static void growArea(World w, EntityPlayer p) {
        BlockPos c=p.getPosition(); int grown=0;
        for(BlockPos pos: BlockPos.getAllInBox(c.add(-20,-5,-20),c.add(20,5,20))) {
            IBlockState st=w.getBlockState(pos); Block b=st.getBlock();
            // Support all IGrowable crops/plants (including modded crops), but never grass or tall grass.
            boolean grassLike = b == Blocks.GRASS || b == Blocks.TALLGRASS || b == Blocks.DOUBLE_PLANT;
            if (!grassLike && b instanceof net.minecraft.block.IGrowable) {
                net.minecraft.block.IGrowable g = (net.minecraft.block.IGrowable) b;
                if (g.canGrow(w, pos, st, false) && g.canUseBonemeal(w, w.rand, pos, st)) {
                    g.grow(w, w.rand, pos, st);
                    grown++;
                }
            }
        }
        p.sendStatusMessage(new TextComponentString("Eternal Dirt: accelerated " + grown + " saplings/crops."), true);
    }
    @SubscribeEvent public void tick(TickEvent.PlayerTickEvent e) {
        if(e.phase!=TickEvent.Phase.END || e.player.world.isRemote) return;
        EntityPlayer p=e.player;
        boolean full=p.getItemStackFromSlot(EntityEquipmentSlot.HEAD).getItem()==helmet && p.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem()==chest && p.getItemStackFromSlot(EntityEquipmentSlot.LEGS).getItem()==legs && p.getItemStackFromSlot(EntityEquipmentSlot.FEET).getItem()==boots;
        if(p.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem()==chest) p.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,40,99,true,false));
        if(p.getItemStackFromSlot(EntityEquipmentSlot.LEGS).getItem()==legs) p.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE,40,0,true,false));
        if(p.getItemStackFromSlot(EntityEquipmentSlot.FEET).getItem()==boots) { p.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION,220,0,true,false)); p.fallDistance=0; }
        if(full) { p.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,40,99,true,false)); p.addPotionEffect(new PotionEffect(MobEffects.REGENERATION,40,4,true,false)); p.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION,40,9,true,false)); }
        ItemStack held=p.getHeldItemMainhand();
        if(full && held.getItem()==sword && p.isSneaking() && p.ticksExisted%20==0) {
            AxisAlignedBB box=p.getEntityBoundingBox().grow(7,4,7);
            for(EntityLivingBase target:p.world.getEntitiesWithinAABB(EntityLivingBase.class,box)) if(target!=p) { target.attackEntityFrom(DamageSource.causePlayerDamage(p),70F); target.addPotionEffect(new PotionEffect(MobEffects.WITHER,100,4)); }
            p.world.playEvent(2001,p.getPosition(),Block.getStateId(Blocks.DIRT.getDefaultState()));
        }
    }
    @SubscribeEvent public void fall(LivingFallEvent e) { if(e.getEntityLiving() instanceof EntityPlayer && ((EntityPlayer)e.getEntityLiving()).getItemStackFromSlot(EntityEquipmentSlot.FEET).getItem()==boots) e.setDamageMultiplier(0); }
    @SubscribeEvent public void hurt(LivingHurtEvent e) {
        if(e.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer p=(EntityPlayer)e.getEntityLiving();
            boolean full=p.getItemStackFromSlot(EntityEquipmentSlot.HEAD).getItem()==helmet && p.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem()==chest && p.getItemStackFromSlot(EntityEquipmentSlot.LEGS).getItem()==legs && p.getItemStackFromSlot(EntityEquipmentSlot.FEET).getItem()==boots;
            if(full && (e.getSource().isMagicDamage() || e.getSource().isFireDamage() || "poison".equals(e.getSource().getDamageType()) || e.getSource().isDamageAbsolute())) e.setAmount(0);
        }
        if(e.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer p=(EntityPlayer)e.getSource().getTrueSource();
            if(p.getHeldItemMainhand().getItem()==shovel && e.getEntityLiving() instanceof EntityLivingBase) { e.getEntityLiving().addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,100,4)); e.getEntityLiving().addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE,100,4)); }
        }
    }
    @SubscribeEvent public void interact(PlayerInteractEvent.RightClickItem e) {
        if(e.getItemStack().getItem()==axe && !e.getWorld().isRemote) { EntityThrownAxe thrown=new EntityThrownAxe(e.getWorld(),e.getEntityPlayer()); thrown.shoot(e.getEntityPlayer(),e.getEntityPlayer().rotationPitch,e.getEntityPlayer().rotationYaw,0,2.5F,0.5F); e.getWorld().spawnEntity(thrown); }
    }
    public static class EntityThrownAxe extends EntityThrowable {
        public EntityThrownAxe(World w){super(w);} public EntityThrownAxe(World w,EntityLivingBase p){super(w,p);}
        @Override protected void onImpact(net.minecraft.util.math.RayTraceResult r) { if(r.entityHit instanceof EntityLivingBase && !world.isRemote) r.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this,getThrower()),90F); if(!world.isRemote) setDead(); }
    }
}

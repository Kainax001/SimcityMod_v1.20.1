package com.kainax00.simcitymod.entity;

import com.kainax00.simcitymod.config.TradeConfig;
import com.kainax00.simcitymod.config.TradeConfig.TradeRecipe;
import com.kainax00.simcitymod.manager.TradeMonitorManager;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;
import java.util.List;
import java.util.OptionalInt;

/**
 * Purpose: The abstract base class for all custom trader NPCs in the SimCity mod.
 * Handles the core trading mechanics, GUI interaction, and AI behaviors.
 * Subclasses must define their specific trade type string and texture path.
 */
public abstract class TraderEntity extends PathfinderMob implements Merchant, InventoryCarrier {

    @Nullable
    private Player tradingPlayer;
    
    @Nullable
    protected MerchantOffers offers; // Cached offers to support client syncing
    
    private final SimpleContainer inventory = new SimpleContainer(8);

    protected TraderEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    /**
     * Defines the key used to fetch trade recipes from TradeConfig.
     * @return The configuration key string (e.g., "mineral", "agri").
     */
    public abstract String getTraderType();

    /**
     * Defines the texture resource path for rendering this entity.
     * @return The resource location string for the texture.
     */
    public abstract String getTexturePath();

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(1, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.isAlive() && !this.isTrading() && !this.isBaby()) {
            if (hand == InteractionHand.MAIN_HAND) {
                if (!this.level().isClientSide) {
                    this.setTradingPlayer(player);
                    this.openTradingScreen(player, this.getDisplayName(), 1);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    /**
     * Retrieves the list of offers for this specific trader type.
     * Fetches raw recipes from TradeConfig and caches them.
     */
    @Override
    public MerchantOffers getOffers() {
        if (this.offers == null) {
            this.offers = new MerchantOffers();
            List<TradeRecipe> recipes = TradeConfig.getTrades(getTraderType());

            if (recipes != null) {
                for (TradeRecipe recipe : recipes) {
                    MerchantOffer offer = recipe.toMerchantOffer();
                    if (offer != null) {
                        this.offers.add(offer);
                    }
                }
            }
        }
        return this.offers;
    }

    /**
     * Sets the merchant offers directly.
     * Required by the Merchant interface for client-side synchronization.
     */
    @Override
    public void overrideOffers(MerchantOffers offers) {
        this.offers = offers;
    }

    /**
     * Callback triggered when a trade is successfully completed.
     * Logs the transaction using the TradeMonitorManager for economy tracking.
     */
    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        this.ambientSoundTime = -this.getAmbientSoundInterval();
        
        if (!this.level().isClientSide()) {
            TradeMonitorManager.onTrade(
                offer.getCostA(),   // Item given by player
                offer.getResult(),  // Item received by player
                this.level().getServer()
            );
        }
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {
        // No action needed for basic traders
    }

    @Override
    public int getVillagerXp() {
        return 0; // These traders do not level up
    }

    @Override
    public void overrideXp(int xp) {
        // XP is fixed
    }

    @Override
    public boolean showProgressBar() {
        return false; // Hide the villager level progress bar
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }

    @Override
    public boolean isClientSide() {
        return this.level().isClientSide();
    }

    @Override
    public void openTradingScreen(Player player, Component displayName, int level) {
        OptionalInt containerId = player.openMenu(new SimpleMenuProvider((id, inventory, p) -> {
            return new MerchantMenu(id, inventory, this);
        }, displayName));
        
        if (containerId.isPresent()) {
            MerchantOffers offers = this.getOffers();
            if (!offers.isEmpty()) {
                player.sendMerchantOffers(
                    containerId.getAsInt(), 
                    offers, 
                    level, 
                    this.getVillagerXp(), 
                    this.showProgressBar(), 
                    this.canRestock()
                );
            }
        }
    }

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        this.tradingPlayer = player;
    }

    @Nullable
    @Override
    public Player getTradingPlayer() {
        return this.tradingPlayer;
    }

    public boolean isTrading() {
        return this.tradingPlayer != null;
    }

    @Override
    public SimpleContainer getInventory() {
        return this.inventory;
    }
}
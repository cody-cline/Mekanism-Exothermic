ServerEvents.recipes(event => {
  event.custom({
    type: 'mekexothermic:metal_reclaiming',
    scrap: { item: 'minecraft:golden_hoe', count: 1 },
    flux: { tag: 'minecraft:sand', count: 1 },
    result: { id: 'minecraft:gold_nugget', count: 5 },
    ticks: 60,
    energy_per_tick: 50
  }).id('mekexothermic:induction_finishing/gold_hoe_example')
})

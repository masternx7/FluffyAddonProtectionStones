# FluffyAddonProtectionStones

ปลั๊กอิน Minecraft สำหรับอนุญาตให้วาง ProtectionStones ในพื้นที่ที่ WorldGuard ป้องกัน build ไว้ (ref: MC-GG)

## Dependencies

- ProtectionStones
- WorldGuard

## Commands

| Command | Description | Permission |
|---------|-------------|------------|
| `/fluffyps reload` | รีโหลดคอนฟิก | `fluffyps.admin` |

### Aliases
- `/fps`
- `/faps`

## Permissions

| Permission | Description |
|------------|-------------|
| `fluffyps.admin` | ใช้คำสั่ง reload |


## การใช้งาน

1. WorldGuard block การวาง block (build: deny)
2. ปลั๊กอินตรวจสอบว่าเป็น ProtectionStone หรือไม่
3. ถ้า alias ตรงกับ config จะ bypass WorldGuard
4. ProtectionStones จะสร้าง region ให้ตามปกติ

import csv 
from typing import Type, List, Any,TypeVar

T = TypeVar("T")  # 泛型：代表任何 DataEntity class

class csv_loader:
    _SECRET = object()  # csvLoader 專用 token 確保只有此class能建立有正確ID的Room(load csv時)
    @staticmethod
    
    def load_from_csv(file_path: str, entity_cls: Type[T]) -> List[T]:
        """將 CSV 讀入並生成 entity_cls 的物件"""

        records: List[T] = []
        try:
            with open(file_path, newline='', encoding='utf-8') as csvfile:
                reader = csv.DictReader(csvfile)

                for row in reader:
                    # 呼叫每個 class 自己的 from_csv
                    obj = entity_cls.from_csv(csv_loader._SECRET,row) # 加上 token 讓 Room 能被正確建立 
                    records.append(obj)

        except FileNotFoundError:
            print(f"[警告] 找不到 {file_path}，無法載入資料。")
        return records

    @staticmethod
    def save_to_csv(file_path: str, records: List[Any]) -> None:
        """將物件資料寫回 CSV (需要物件實作 to_dict)"""

        if not records:
            print("[警告] 沒有資料可保存。")
            return

        # 第一個元素的 to_dict() 用來決定 CSV 欄位
        fieldnames = list(records[0].to_dict().keys())

        with open(file_path, "w", newline='', encoding="utf-8") as csvfile:
            writer = csv.DictWriter(csvfile, fieldnames=fieldnames)
            writer.writeheader()

            for rec in records:
                writer.writerow(rec.to_dict())


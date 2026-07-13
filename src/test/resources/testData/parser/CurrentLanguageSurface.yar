package main

error LocalFailure
pub error PublicFailure

pub struct Record[T] {
    pub value T
    hidden i32
}

enum Result {
    Value { value i32 }
    Empty
}

fn defaults() void {
    var count i32
    point := Record[i32]{value: 1}
    values := [3]i32{1}
    {
        nested := count
    }
}
